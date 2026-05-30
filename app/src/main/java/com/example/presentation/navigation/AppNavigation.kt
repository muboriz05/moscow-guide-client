package com.example.presentation.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.MoscowGuideApplication
import com.example.presentation.admin.AddPlaceScreen
import com.example.presentation.admin.AdminScreen
import com.example.presentation.auth.AuthViewModel
import com.example.presentation.auth.LoginScreen
import com.example.presentation.auth.RegisterScreen
import com.example.presentation.details.DetailsScreen
import com.example.presentation.details.DetailsViewModel
import com.example.presentation.favorites.FavoritesScreen
import com.example.presentation.favorites.FavoritesViewModel
import com.example.presentation.home.HomeScreen
import com.example.presentation.home.HomeViewModel
import com.example.presentation.profile.ProfileScreen
import com.example.presentation.profile.ProfileViewModel
import com.example.presentation.search.SearchScreen
import com.example.presentation.search.SearchViewModel

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val app = context.applicationContext as MoscowGuideApplication
    val navController = rememberNavController()

    // Single AuthViewModel for managing user sign-in state
    val authViewModel: AuthViewModel = viewModel(
        initializer = {
            AuthViewModel(
                loginUseCase = app.container.loginUseCase,
                registerUseCase = app.container.registerUseCase,
                logoutUseCase = app.container.logoutUseCase,
                getCurrentUserUseCase = app.container.getCurrentUserUseCase
            )
        }
    )

    val currentUser by authViewModel.currentUser.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Check if bottom navigation is appropriate for current tab route
    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Search.route,
        Screen.Favorites.route,
        Screen.Profile.route
    )

    // Set starting route based on offline-saved session
    val startDestination = if (currentUser != null) Screen.Home.route else Screen.Login.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    // Home tab
                    NavigationBarItem(
                        selected = currentRoute == Screen.Home.route,
                        onClick = {
                            if (currentRoute != Screen.Home.route) {
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Главная") },
                        label = { Text("Главная") },
                        modifier = Modifier.testTag("nav_home_tab")
                    )

                    // Search tab
                    NavigationBarItem(
                        selected = currentRoute == Screen.Search.route,
                        onClick = {
                            if (currentRoute != Screen.Search.route) {
                                navController.navigate(Screen.Search.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.Search, contentDescription = "Поиск") },
                        label = { Text("Поиск") },
                        modifier = Modifier.testTag("nav_search_tab")
                    )

                    // Favorites tab
                    NavigationBarItem(
                        selected = currentRoute == Screen.Favorites.route,
                        onClick = {
                            if (currentRoute != Screen.Favorites.route) {
                                navController.navigate(Screen.Favorites.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.Favorite, contentDescription = "Избранное") },
                        label = { Text("Избранное") },
                        modifier = Modifier.testTag("nav_favorites_tab")
                    )

                    // Profile tab
                    NavigationBarItem(
                        selected = currentRoute == Screen.Profile.route,
                        onClick = {
                            if (currentRoute != Screen.Profile.route) {
                                navController.navigate(Screen.Profile.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Профиль") },
                        label = { Text("Профиль") },
                        modifier = Modifier.testTag("nav_profile_tab")
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Login view
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }

            // Register view
            composable(Screen.Register.route) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateBack = {
                        navController.navigateUp()
                    }
                )
            }

            // Home view
            composable(Screen.Home.route) {
                val homeViewModel: HomeViewModel = viewModel(
                    initializer = {
                        HomeViewModel(
                            getPlacesUseCase = app.container.getPlacesUseCase,
                            toggleFavoriteUseCase = app.container.toggleFavoriteUseCase,
                            repository = app.container.placeRepository
                        )
                    }
                )
                HomeScreen(
                    viewModel = homeViewModel,
                    currentUser = currentUser,
                    onNavigateToDetails = { id ->
                        navController.navigate(Screen.Details.createRoute(id))
                    },
                    placeRepository = app.container.placeRepository
                )
            }

            // Search view
            composable(Screen.Search.route) {
                val searchViewModel: SearchViewModel = viewModel(
                    initializer = {
                        SearchViewModel(
                            searchPlacesUseCase = app.container.searchPlacesUseCase,
                            toggleFavoriteUseCase = app.container.toggleFavoriteUseCase
                        )
                    }
                )
                SearchScreen(
                    viewModel = searchViewModel,
                    onNavigateToDetails = { id ->
                        navController.navigate(Screen.Details.createRoute(id))
                    },
                    placeRepository = app.container.placeRepository
                )
            }

            // Favorites view
            composable(Screen.Favorites.route) {
                val favoritesViewModel: FavoritesViewModel = viewModel(
                    initializer = {
                        FavoritesViewModel(
                            getFavoritesUseCase = app.container.getFavoritesUseCase,
                            toggleFavoriteUseCase = app.container.toggleFavoriteUseCase
                        )
                    }
                )
                FavoritesScreen(
                    viewModel = favoritesViewModel,
                    onNavigateToDetails = { id ->
                        navController.navigate(Screen.Details.createRoute(id))
                    },
                    placeRepository = app.container.placeRepository
                )
            }

            // Profile view
            composable(Screen.Profile.route) {
                val profileViewModel: ProfileViewModel = viewModel(
                    initializer = {
                        ProfileViewModel(
                            getCurrentUserUseCase = app.container.getCurrentUserUseCase,
                            getFavoritesUseCase = app.container.getFavoritesUseCase,
                            logoutUseCase = app.container.logoutUseCase
                        )
                    }
                )
                ProfileScreen(
                    viewModel = profileViewModel,
                    onLogoutClick = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onNavigateToAdmin = {
                        navController.navigate(Screen.Admin.route)
                    }
                )
            }

            // Admin view
            composable(Screen.Admin.route) {
                AdminScreen(
                    repository = app.container.placeRepository,
                    onNavigateToAddPlace = {
                        navController.navigate(Screen.AddPlace.route)
                    },
                    onNavigateBack = {
                        navController.navigateUp()
                    }
                )
            }

            // Add Place view
            composable(Screen.AddPlace.route) {
                AddPlaceScreen(
                    repository = app.container.placeRepository,
                    onNavigateBack = {
                        navController.navigateUp()
                    }
                )
            }

            // Details view
            composable(
                route = Screen.Details.route,
                arguments = listOf(navArgument("placeId") { type = NavType.IntType })
            ) { backStackEntry ->
                val placeId = backStackEntry.arguments?.getInt("placeId") ?: 1
                val detailsViewModel: DetailsViewModel = viewModel(
                    initializer = {
                        DetailsViewModel(
                            placeId = placeId,
                            repository = app.container.placeRepository,
                            toggleFavoriteUseCase = app.container.toggleFavoriteUseCase
                        )
                    }
                )
                DetailsScreen(
                    viewModel = detailsViewModel,
                    onNavigateBack = {
                        navController.navigateUp()
                    }
                )
            }
        }
    }
}
