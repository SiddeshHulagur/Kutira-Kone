package com.kutirakone.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.kutirakone.ui.screens.*
import com.kutirakone.ui.theme.EcoDarkGreen
import com.kutirakone.viewmodel.MainViewModel
import com.kutirakone.viewmodel.RequestViewModel
import com.kutirakone.viewmodel.ScrapViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    mainViewModel: MainViewModel,
    scrapViewModel: ScrapViewModel,
    requestViewModel: RequestViewModel
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }

    val showBottomNav = currentRoute in listOf(
        Screen.Home.route,
        Screen.Map.route,
        Screen.Upload.route,
        Screen.Profile.route
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomNav) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    tonalElevation = 16.dp,
                    color = Color.White
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomNavItem(
                            icon = if (currentRoute == Screen.Home.route) Icons.Default.Home else Icons.Outlined.Home,
                            label = "Home",
                            selected = currentRoute == Screen.Home.route,
                            onClick = { navController.navigate(Screen.Home.route) }
                        )
                        BottomNavItem(
                            icon = if (currentRoute == Screen.Map.route) Icons.Default.Map else Icons.Outlined.Map,
                            label = "Map",
                            selected = currentRoute == Screen.Map.route,
                            onClick = { navController.navigate(Screen.Map.route) }
                        )
                        
                        // Upload Fab Item
                        Box(
                            modifier = Modifier
                                .size(64.dp, 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (currentRoute == Screen.Upload.route) Color(0xFF1B4332) else Color(0xFFECF3EC))
                                .clickable { navController.navigate(Screen.Upload.route) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "Upload",
                                    tint = if (currentRoute == Screen.Upload.route) Color.White else Color(0xFF1B4332),
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    "Upload",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (currentRoute == Screen.Upload.route) Color.White else Color(0xFF1B4332)
                                )
                            }
                        }

                        BottomNavItem(
                            icon = if (currentRoute == Screen.Profile.route) Icons.Default.Person else Icons.Outlined.Person,
                            label = "Profile",
                            selected = currentRoute == Screen.Profile.route,
                            onClick = { navController.navigate(Screen.Profile.route) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(onNavigate = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                })
            }
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = scrapViewModel, 
                    onScrapClick = { id ->
                        navController.navigate(Screen.Details.createRoute(id))
                    },
                    onRequestClick = { id ->
                        navController.navigate(Screen.Request.createRoute(id))
                    }
                )
            }
            composable(Screen.Map.route) {
                MapScreen(viewModel = scrapViewModel, onScrapClick = { id ->
                    navController.navigate(Screen.Details.createRoute(id))
                })
            }
            composable(Screen.Upload.route) {
                UploadScreen(scrapViewModel = scrapViewModel, onSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Upload.route) { inclusive = true }
                    }
                })
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    mainViewModel = mainViewModel,
                    scrapViewModel = scrapViewModel,
                    requestViewModel = requestViewModel,
                    onScrapClick = { id -> navController.navigate(Screen.Details.createRoute(id)) },
                    onNavigateToUpload = { navController.navigate(Screen.Upload.route) },
                    onNavigateToMyRequests = { navController.navigate(Screen.MyRequests.route) }
                )
            }
            composable(Screen.Details.route) { backStackEntry ->
                val scrapId = backStackEntry.arguments?.getString("scrapId") ?: ""
                DetailsScreen(
                    scrapId = scrapId,
                    scrapViewModel = scrapViewModel,
                    mainViewModel = mainViewModel,
                    onRequestClick = { navController.navigate(Screen.Request.createRoute(scrapId)) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Request.route) { backStackEntry ->
                val scrapId = backStackEntry.arguments?.getString("scrapId") ?: ""
                RequestScreen(
                    scrapId = scrapId,
                    scrapViewModel = scrapViewModel,
                    requestViewModel = requestViewModel,
                    onBack = { navController.popBackStack() },
                    onSuccess = { navController.popBackStack() }
                )
            }
            composable(Screen.MyRequests.route) {
                MyRequestsScreen(requestViewModel = requestViewModel, onBack = { navController.popBackStack() })
            }
        }
    }
}

@Composable
fun BottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) Color(0xFF1B4332) else Color.Gray,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) Color(0xFF1B4332) else Color.Gray
        )
    }
}
