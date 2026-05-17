package com.kutirakone.data.repo

import android.net.Uri
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.kutirakone.data.model.Scrap
import com.kutirakone.data.model.SwapRequest
import com.kutirakone.data.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID
import java.util.Date
import kotlin.math.*

class KutiraRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val usersCollection = firestore.collection("users")
    private val scrapsCollection = firestore.collection("scraps")
    private val requestsCollection = firestore.collection("requests")

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Centralized In-Memory State for Instant Updates & Demo Fallback
    private val _scraps = MutableStateFlow<List<Scrap>>(emptyList())
    private val _requests = MutableStateFlow<List<SwapRequest>>(emptyList())

    val currentUserId: Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.uid ?: "DEMO_USER_ID")
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.stateIn(repositoryScope, SharingStarted.Eagerly, "DEMO_USER_ID")

    val userProfile: Flow<User?> = combine(currentUserId, _scraps) { uid, scraps ->
        if (uid == null) return@combine null
        
        if (uid == "DEMO_USER_ID") {
            User(
                id = uid,
                name = "Siddesh",
                uploadsCount = scraps.count { it.ownerId == uid },
                reusedWeight = "12kg",
                swapsCount = 14,
                karmaPoints = 240,
                imageUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400" // Professional male profile
            )
        } else {
            // For real users, we still fetch from Firestore but could also calculate count from scraps
            val baseUser = try {
                firestore.collection("users").document(uid).get().await().toObject(User::class.java)
            } catch (e: Exception) { null }
            
            baseUser?.copy(uploadsCount = scraps.count { it.ownerId == uid })
        }
    }.stateIn(repositoryScope, SharingStarted.Lazily, null)

    init {
        // Start listening to Firestore in the background
        repositoryScope.launch {
            listenToScrapsRealtime().collect { _scraps.value = it }
        }
        repositoryScope.launch {
            listenToRequestsRealtime().collect { _requests.value = it }
        }
    }

    fun getCurrentUserId(): String? = auth.currentUser?.uid ?: "DEMO_USER_ID"

    suspend fun anonymousLogin(): String? {
        return try {
            val result = auth.signInAnonymously().await()
            val uid = result.user?.uid
            if (uid != null) {
                val userDoc = usersCollection.document(uid).get().await()
                if (!userDoc.exists()) {
                    val user = User(id = uid, name = "Kutira User ${uid.takeLast(4)}")
                    usersCollection.document(uid).set(user).await()
                }
            }
            uid
        } catch (e: Exception) {
            Log.e("KutiraRepository", "Anonymous login failed, using DEMO_USER_ID", e)
            "DEMO_USER_ID"
        }
    }

    suspend fun getUserProfile(uid: String): User? {
        if (uid == "DEMO_USER_ID") return User(
            id = uid, 
            name = "Siddesh", 
            uploadsCount = _scraps.value.count { it.ownerId == uid },
            reusedWeight = "12kg",
            swapsCount = 14,
            karmaPoints = 240,
            imageUrl = ""
        )
        return try {
            usersCollection.document(uid).get().await().toObject(User::class.java)
        } catch (e: Exception) {
            Log.e("KutiraRepository", "Get user profile failed", e)
            null
        }
    }

    fun uploadScrap(scrap: Scrap, imageUri: Uri): String {
        val scrapId = UUID.randomUUID().toString()
        val currentUid = getCurrentUserId() ?: "DEMO_USER_ID"
        
        // 1. Use Local URI for instant UI feedback (the "Original Image")
        val localImageUrl = imageUri.toString()
        
        val finalScrapLocal = scrap.copy(
            id = scrapId, 
            imageUrl = localImageUrl, 
            ownerId = currentUid,
            ownerName = if (currentUid == "DEMO_USER_ID") "Siddesh" else scrap.ownerName,
            createdAt = Date(),
            isAvailable = true
        )

        // 2. Instant Local Update
        _scraps.value = (listOf(finalScrapLocal) + _scraps.value)

        // 3. Perform background upload to Firebase
        repositoryScope.launch {
            try {
                var downloadUrl = localImageUrl // Fallback
                
                try {
                    val storageRef = storage.reference.child("scraps/$scrapId.jpg")
                    storageRef.putFile(imageUri).await()
                    downloadUrl = storageRef.downloadUrl.await().toString()
                } catch (e: Exception) {
                    Log.e("KutiraRepository", "Storage upload failed, using local URI for now", e)
                }
                
                val finalScrapRemote = finalScrapLocal.copy(imageUrl = downloadUrl)

                // Update Firestore
                scrapsCollection.document(scrapId).set(finalScrapRemote).await()

                // Update user's upload count in Firestore
                if (currentUid != "DEMO_USER_ID") {
                    usersCollection.document(currentUid).update("uploadsCount", FieldValue.increment(1)).await()
                }
                
                // Optionally update local state with remote URL for permanent sync
                _scraps.value = _scraps.value.map { if (it.id == scrapId) finalScrapRemote else it }
            } catch (e: Exception) {
                Log.e("KutiraRepository", "Firestore upload failed", e)
            }
        }
        
        return scrapId
    }

    suspend fun deleteScrap(scrapId: String) {
        // 1. Instant Local Update
        _scraps.value = _scraps.value.filter { it.id != scrapId }

        try {
            scrapsCollection.document(scrapId).delete().await()
        } catch (e: Exception) {
            Log.e("KutiraRepository", "Firestore delete failed", e)
        }
    }

    suspend fun sendRequest(request: SwapRequest) {
        val requestId = UUID.randomUUID().toString()
        val currentUid = getCurrentUserId() ?: "DEMO_USER_ID"
        val currentUser = getUserProfile(currentUid)
        
        val finalRequest = request.copy(
            id = requestId, 
            requesterId = currentUid,
            requesterName = currentUser?.name ?: "Siddesh",
            createdAt = Date(),
            status = "pending"
        )

        // Instant Local Update
        _requests.value = (listOf(finalRequest) + _requests.value)

        try {
            requestsCollection.document(requestId).set(finalRequest).await()
        } catch (e: Exception) {
            Log.e("KutiraRepository", "Firestore request failed, but kept in local state", e)
        }
    }

    suspend fun updateRequestStatus(requestId: String, status: String) {
        // Instant Local Update
        _requests.value = _requests.value.map {
            if (it.id == requestId) it.copy(status = status) else it
        }

        try {
            requestsCollection.document(requestId).update("status", status).await()
        } catch (e: Exception) {
            Log.e("KutiraRepository", "Firestore status update failed", e)
        }
    }

    fun listenToScraps(): Flow<List<Scrap>> = _scraps

    private fun listenToScrapsRealtime(): Flow<List<Scrap>> = callbackFlow {
        val registration = scrapsCollection
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(getDummyScraps())
                    return@addSnapshotListener
                }
                
                val scraps = mutableListOf<Scrap>()
                if (snapshot == null || snapshot.isEmpty) {
                    trySend(getDummyScraps())
                    return@addSnapshotListener
                }

                snapshot.documents.forEach { doc ->
                    try {
                        doc.toObject(Scrap::class.java)?.let { scraps.add(it) }
                    } catch (e: Exception) { }
                }
                
                val currentLat = 12.9716
                val currentLon = 77.5946
                
                val updatedScraps = (scraps + getDummyScraps().filter { d -> scraps.none { it.id == d.id } })
                    .filter { it.isAvailable }
                    .map { it.copy(distance = calculateDistance(currentLat, currentLon, it.latitude, it.longitude)) }
                    .sortedByDescending { it.createdAt?.time ?: 0L }

                trySend(updatedScraps)
            }
        awaitClose { registration.remove() }
    }

    private fun listenToRequestsRealtime(): Flow<List<SwapRequest>> = callbackFlow {
        val registration = requestsCollection
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || snapshot.isEmpty) {
                    trySend(getDemoIncomingRequests() + getDemoMyRequests())
                    return@addSnapshotListener
                }
                
                val requests = mutableListOf<SwapRequest>()
                snapshot.documents.forEach { doc ->
                    try {
                        doc.toObject(SwapRequest::class.java)?.let { requests.add(it) }
                    } catch (e: Exception) { }
                }
                
                // Combine Firestore with unique demo requests
                val demoReqs = getDemoIncomingRequests() + getDemoMyRequests()
                val combined = (requests + demoReqs.filter { d -> requests.none { it.id == d.id } })
                    .sortedByDescending { it.createdAt?.time ?: 0L }

                trySend(combined)
            }
        awaitClose { registration.remove() }
    }

    fun listenToMyUploads(userId: String): Flow<List<Scrap>> = _scraps.map { list ->
        list.filter { it.ownerId == userId }
    }

    fun listenToIncomingRequests(userId: String): Flow<List<SwapRequest>> = _requests.map { list ->
        list.filter { it.ownerId == userId }
    }

    fun listenToMyRequests(userId: String): Flow<List<SwapRequest>> = _requests.map { list ->
        list.filter { it.requesterId == userId }
    }

    private fun getDummyScraps(): List<Scrap> {
        val currentLat = 12.9716
        val currentLon = 77.5946
        return listOf(
            Scrap(
                id = "d1",
                title = "Kanchi Silk Borders",
                description = "Traditional silk borders with gold zari. Perfect for ethnic pouches or hair ties.",
                material = "Silk",
                size = "2 meters",
                scrapType = "Swap",
                wantedMaterial = "Cotton bits",
                latitude = 12.9784,
                longitude = 77.6008, 
                ownerName = "Rajeshwari S.",
                ownerId = "RAJ_ID",
                imageUrl = "https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?w=800" // Silk texture
            ),
            Scrap(
                id = "d2",
                title = "Handloom Cotton Bits",
                description = "Soft handloom cotton scraps in various colors. Ideal for patchwork quilts.",
                material = "Cotton",
                size = "Small Bundle",
                scrapType = "Free",
                latitude = 12.9644,
                longitude = 77.5801, 
                ownerName = "Lakshmi Tailors",
                ownerId = "LAK_ID",
                imageUrl = "https://images.unsplash.com/photo-1590736961142-704505f77864?w=800" // Cotton fabric
            ),
            Scrap(
                id = "d3",
                title = "Embroidered Net Fabric",
                description = "Floral embroidery on net fabric leftovers from a bridal gown project.",
                material = "Silk",
                size = "0.5 meters",
                scrapType = "Paid",
                price = "80",
                latitude = 12.9762,
                longitude = 77.5919, 
                ownerName = "Siddesh",
                ownerId = "SID_ID",
                imageUrl = "https://images.unsplash.com/photo-1512413316925-fd4793431817?w=800" // Embroidered texture
            ),
            Scrap(
                id = "d4",
                title = "Heavy Linen Remnants",
                description = "Durable beige linen pieces. Great for rustic DIY home decor.",
                material = "Linen",
                size = "0.8 meters",
                scrapType = "Swap",
                wantedMaterial = "Denim or Silk",
                latitude = 12.9801,
                longitude = 77.5892, 
                ownerName = "Naveen Kumar",
                ownerId = "NAV_ID",
                imageUrl = "https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?w=800" // Linen texture
            ),
            Scrap(
                id = "d5",
                title = "Printed Kalamkari Bits",
                description = "Traditional hand-printed Kalamkari scraps. Unique patterns for small projects.",
                material = "Cotton",
                size = "Bag of bits",
                scrapType = "Free",
                latitude = 12.9641,
                longitude = 77.6011, 
                ownerName = "Artisan Corner",
                ownerId = "ART_ID",
                imageUrl = "https://images.unsplash.com/photo-1588691338104-12965330897c?w=800" // Patterned cloth
            ),
            Scrap(
                id = "d6",
                title = "Merino Wool Scraps",
                description = "Warm wool pieces for winter crafts. Premium quality leftovers.",
                material = "Wool",
                size = "Small box",
                scrapType = "Paid",
                price = "200",
                latitude = 12.9616,
                longitude = 77.5946, 
                ownerName = "Meera Nair",
                ownerId = "MEE_ID",
                imageUrl = "https://images.unsplash.com/photo-1584992236310-6edddc08acff?w=800" // Woolen texture
            ),
            Scrap(
                id = "d7",
                title = "Denim Jacket Offcuts",
                description = "Sturdy blue denim offcuts. Perfect for bag making or patching.",
                material = "Denim",
                size = "Mixed pieces",
                scrapType = "Swap",
                wantedMaterial = "Linen pieces",
                latitude = 12.9716,
                longitude = 77.6146, 
                ownerName = "Zoya Ahmed",
                ownerId = "ZOY_ID",
                imageUrl = "https://images.unsplash.com/photo-1542272604-787c3835535d?w=800" // Denim close-up
            )
        ).map { it.copy(distance = calculateDistance(currentLat, currentLon, it.latitude, it.longitude)) }
    }

    private fun getDemoMyUploads(): List<Scrap> {
        return listOf(
            Scrap(id = "mu1", title = "Blue Cotton Quilt Bits", description = "Assorted blue cotton scraps from a quilting project.", material = "Cotton", size = "Small Bundle", scrapType = "Free", ownerName = "Siddesh", ownerId = "DEMO_USER_ID", imageUrl = "https://images.unsplash.com/photo-1590736961142-704505f77864?w=800"), // Cotton bundle
            Scrap(id = "mu2", title = "Linen Tailoring Strips", description = "High-quality beige linen strips leftover from custom tailoring.", material = "Linen", size = "2 meters", scrapType = "Swap", wantedMaterial = "Silk strips", ownerName = "Siddesh", ownerId = "DEMO_USER_ID", imageUrl = "https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?w=800"), // Linen texture
            Scrap(id = "mu3", title = "Denim Jacket Offcuts", description = "Sturdy raw denim offcuts. Perfect for small bags or patches.", material = "Denim", size = "Mixed pieces", scrapType = "Paid", price = "50", ownerName = "Siddesh", ownerId = "DEMO_USER_ID", imageUrl = "https://images.unsplash.com/photo-1542272604-787c3835535d?w=800"), // Denim close up
            Scrap(id = "mu4", title = "Silk Saree Leftovers", description = "Pure silk fragments with zari borders.", material = "Silk", size = "0.5 meters", scrapType = "Swap", wantedMaterial = "Cotton bits", ownerName = "Siddesh", ownerId = "DEMO_USER_ID", imageUrl = "https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?w=800") // Silk texture
        )
    }

    private fun getDemoIncomingRequests(): List<SwapRequest> {
        return listOf(
            SwapRequest(
                id = "ir1", 
                scrapName = "Blue Cotton Quilt Bits", 
                requesterName = "Rajeshwari S.", 
                message = "Can I use this cotton scrap for patchwork bags?", 
                exchangeType = "Free",
                status = "pending", 
                ownerId = "DEMO_USER_ID",
                scrapImage = "https://images.unsplash.com/photo-1590736961142-704505f77864?w=800", // Cotton bundle
                createdAt = Date(System.currentTimeMillis() - 3600000)
            ),
            SwapRequest(
                id = "ir2", 
                scrapName = "Linen Tailoring Strips", 
                requesterName = "Vijay Iyer", 
                message = "I have silk scraps to swap for these linen strips.", 
                offeredMaterial = "Green Silk bits",
                exchangeType = "Swap",
                status = "accepted", 
                ownerId = "DEMO_USER_ID",
                scrapImage = "https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?w=800", // Linen texture
                createdAt = Date(System.currentTimeMillis() - 86400000)
            )
        )
    }

    private fun getDemoMyRequests(): List<SwapRequest> {
        return listOf(
            SwapRequest(
                id = "mr1", 
                scrapName = "Kanchi Silk Borders", 
                requesterName = "Siddesh", 
                requesterId = "DEMO_USER_ID",
                message = "I need silk borders for my hair accessories project!", 
                offeredMaterial = "Mixed cotton remnants",
                exchangeType = "Swap",
                status = "pending", 
                scrapImage = "https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?w=800", // Silk close up
                createdAt = Date(System.currentTimeMillis() - 7200000)
            ),
            SwapRequest(
                id = "mr3", 
                scrapName = "Indigo Cotton Bits", 
                requesterName = "Siddesh", 
                requesterId = "DEMO_USER_ID",
                message = "These indigo prints are perfect for my quilt.", 
                exchangeType = "Free",
                status = "accepted", 
                scrapImage = "https://images.unsplash.com/photo-1606115915090-be1b5a46e065?w=800", // Indigo cloth
                createdAt = Date(System.currentTimeMillis() - 129600000)
            )
        )
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371 // Radius of the earth in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c // Distance in km
    }

    suspend fun addDummyData() {
        try {
            val count = scrapsCollection.limit(1).get().await().size()
            if (count > 0) return 

            val currentLat = 12.9716
            val currentLon = 77.5946

            val dummyScraps = listOf(
                Scrap(
                    title = "Indigo Cotton Bits",
                    description = "Hand-dyed indigo cotton scraps. Ideal for traditional quilting projects.",
                    imageUrl = "https://images.unsplash.com/photo-1606115915090-be1b5a46e065?w=800", // Indigo cloth
                    material = "Cotton",
                    size = "Small Bundle",
                    scrapType = "Free",
                    ownerName = "Aavya Sharma",
                    ownerId = "AAV_ID",
                    latitude = currentLat + 0.012,
                    longitude = currentLon + 0.008
                ),
                Scrap(
                    title = "Golden Silk Borders",
                    description = "Traditional zari silk borders. Perfect for fancy hair accessories.",
                    imageUrl = "https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?w=800", // Silk texture
                    material = "Silk",
                    size = "1.5 meters",
                    scrapType = "Swap",
                    wantedMaterial = "Cotton strips",
                    ownerName = "Siddesh",
                    ownerId = "SID_ID",
                    latitude = currentLat - 0.008,
                    longitude = currentLon + 0.015
                ),
                Scrap(
                    title = "Textured Wool Scraps",
                    description = "High-quality merino wool pieces for felt crafts or winter accessories.",
                    imageUrl = "https://images.unsplash.com/photo-1584992236310-6edddc08acff?w=800", // Woolen texture
                    material = "Wool",
                    size = "Small Box",
                    scrapType = "Paid",
                    price = "120",
                    ownerName = "Meera Nair",
                    ownerId = "MEE_ID",
                    latitude = currentLat + 0.018,
                    longitude = currentLon - 0.012
                ),
                Scrap(
                    title = "Natural Linen Strips",
                    description = "Breathable beige linen strips. Perfect for rustic DIY projects.",
                    imageUrl = "https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?w=800", // Linen texture
                    material = "Linen",
                    size = "2 meters",
                    scrapType = "Free",
                    ownerName = "Naveen Kumar",
                    ownerId = "NAV_ID",
                    latitude = currentLat - 0.020,
                    longitude = currentLon - 0.005
                ),
                Scrap(
                    title = "Frayed Denim Offcuts",
                    description = "Authentic indigo denim scraps with natural fraying. Great for patchwork.",
                    imageUrl = "https://images.unsplash.com/photo-1542272604-787c3835535d?w=800", // Denim close-up
                    material = "Denim",
                    size = "Mixed sizes",
                    scrapType = "Swap",
                    wantedMaterial = "Linen or Velvet",
                    ownerName = "Zoya Ahmed",
                    ownerId = "ZOY_ID",
                    latitude = currentLat + 0.005,
                    longitude = currentLon + 0.025
                )
            )

            for (scrap in dummyScraps) {
                val id = UUID.randomUUID().toString()
                scrapsCollection.document(id).set(scrap.copy(id = id, createdAt = Date())).await()
            }
        } catch (e: Exception) {
            Log.e("KutiraRepository", "Failed to add dummy data", e)
        }
    }
}
