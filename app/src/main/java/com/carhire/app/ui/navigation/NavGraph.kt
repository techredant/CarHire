package com.carhire.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Support
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.carhire.app.data.model.VehicleCategory
import com.carhire.app.ui.components.CarHireBottomBar
import com.carhire.app.ui.components.UserAvatar
import com.carhire.app.ui.screens.auth.LoginScreen
import com.carhire.app.ui.screens.auth.OnboardingScreen
import com.carhire.app.ui.screens.auth.RegisterScreen
import com.carhire.app.ui.screens.auth.SplashScreen
import com.carhire.app.ui.screens.auth.WelcomeScreen
import com.carhire.app.ui.screens.booking.BookingScreen
import com.carhire.app.ui.screens.booking.BookingSuccessScreen
import com.carhire.app.ui.screens.booking.PaymentScreen
import com.carhire.app.ui.screens.bookings.MyBookingsScreen
import com.carhire.app.ui.screens.favorites.FavoritesScreen
import com.carhire.app.ui.screens.home.HomeScreen
import com.carhire.app.ui.screens.profile.EditProfileScreen
import com.carhire.app.ui.screens.profile.HelpSupportScreen
import com.carhire.app.ui.screens.profile.NotificationsScreen
import com.carhire.app.ui.screens.profile.PaymentMethodsScreen
import com.carhire.app.ui.screens.profile.ProfileScreen
import com.carhire.app.ui.screens.profile.SettingsScreen
import com.carhire.app.ui.screens.vehicle.VehicleDetailScreen
import com.carhire.app.ui.screens.vehicle.VehicleListScreen
import com.carhire.app.viewmodel.AppViewModel
import com.carhire.app.viewmodel.AuthViewModel
import com.carhire.app.viewmodel.BookingViewModel
import com.carhire.app.viewmodel.BookingsViewModel
import com.carhire.app.viewmodel.HomeViewModel
import com.carhire.app.viewmodel.NotificationsViewModel
import com.carhire.app.viewmodel.VehicleDetailViewModel
import com.carhire.app.viewmodel.VehicleListViewModel
import kotlinx.coroutines.launch

private val bottomBarRoutes = setOf(
    Routes.HOME,
    Routes.MY_BOOKINGS,
    Routes.FAVORITES,
    Routes.PROFILE
)

@Composable
fun CarHireNavGraph(
    appViewModel: AppViewModel,
    navController: NavHostController = rememberNavController()
) {
    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(onNavigate = { navController.navigate(Routes.ONBOARDING) { popUpTo(Routes.SPLASH) { inclusive = true } } })
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onSkip = { navController.navigate(Routes.WELCOME) { popUpTo(Routes.ONBOARDING) { inclusive = true } } },
                onGetStarted = { navController.navigate(Routes.WELCOME) { popUpTo(Routes.ONBOARDING) { inclusive = true } } }
            )
        }
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onSignIn = { navController.navigate(Routes.LOGIN) },
                onCreateAccount = { navController.navigate(Routes.REGISTER) },
                onContinueAsGuest = {
                    appViewModel.continueAsGuest()
                    navController.navigate(Routes.MAIN) { popUpTo(Routes.WELCOME) { inclusive = true } }
                }
            )
        }
        composable(Routes.LOGIN) {
            val authViewModel: AuthViewModel = viewModel()
            LoginScreen(
                viewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onLoginSuccess = { email ->
                    appViewModel.signInAsUser(email)
                    navController.navigate(Routes.MAIN) { popUpTo(Routes.WELCOME) { inclusive = true } }
                },
                onForgotPassword = { }
            )
        }
        composable(Routes.REGISTER) {
            val authViewModel: AuthViewModel = viewModel()
            RegisterScreen(
                viewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onRegisterSuccess = { name, email, phone ->
                    appViewModel.signInAsUser(email)
                    appViewModel.updateProfile(name, email, phone)
                    navController.navigate(Routes.MAIN) { popUpTo(Routes.WELCOME) { inclusive = true } }
                }
            )
        }
        composable(Routes.MAIN) {
            MainShell(appViewModel = appViewModel, rootNavController = navController)
        }
        composable(
            route = Routes.VEHICLE_LIST,
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStack ->
            val categoryName = backStack.arguments?.getString("category") ?: "ALL"
            val category = VehicleCategory.entries.find { it.name == categoryName } ?: VehicleCategory.ALL
            val listViewModel: VehicleListViewModel = viewModel()
            androidx.compose.runtime.LaunchedEffect(category, appViewModel.vehicleListSearchQuery) {
                listViewModel.updateCategory(category)
                listViewModel.updateSearchQuery(appViewModel.vehicleListSearchQuery)
                listViewModel.updateLoading(true)
                kotlinx.coroutines.delay(600)
                listViewModel.updateLoading(false)
            }
            VehicleListScreen(
                viewModel = listViewModel,
                appViewModel = appViewModel,
                onBack = { navController.popBackStack() },
                onNavigateToDetail = { id -> navController.navigate(Routes.vehicleDetail(id)) }
            )
        }
        composable(
            route = Routes.VEHICLE_DETAIL,
            arguments = listOf(navArgument("vehicleId") { type = NavType.StringType })
        ) { backStack ->
            val vehicleId = backStack.arguments?.getString("vehicleId") ?: return@composable
            VehicleDetailScreen(
                vehicleId = vehicleId,
                viewModel = viewModel(),
                appViewModel = appViewModel,
                onBack = { navController.popBackStack() },
                onRentNow = { id ->
                    appViewModel.resetBookingDraft(id)
                    navController.navigate(Routes.booking(id))
                }
            )
        }
        composable(
            route = Routes.BOOKING,
            arguments = listOf(navArgument("vehicleId") { type = NavType.StringType })
        ) { backStack ->
            val vehicleId = backStack.arguments?.getString("vehicleId") ?: return@composable
            BookingScreen(
                vehicleId = vehicleId,
                viewModel = viewModel(),
                appViewModel = appViewModel,
                onBack = { navController.popBackStack() },
                onContinueToPayment = { navController.navigate(Routes.PAYMENT) }
            )
        }
        composable(Routes.PAYMENT) {
            val draft = appViewModel.bookingDraft
            PaymentScreen(
                vehicleId = draft.vehicleId.ifBlank { "v1" },
                bookingViewModel = viewModel(),
                appViewModel = appViewModel,
                onBack = { navController.popBackStack() },
                onPaymentSuccess = {
                    navController.navigate(Routes.BOOKING_SUCCESS) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                }
            )
        }
        composable(Routes.BOOKING_SUCCESS) {
            BookingSuccessScreen(
                booking = appViewModel.lastCompletedBooking,
                onDownloadReceipt = { },
                onBackToHome = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.MAIN) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen(
                viewModel = viewModel(),
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(appViewModel = appViewModel, onBack = { navController.popBackStack() })
        }
        composable(Routes.HELP) {
            HelpSupportScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.EDIT_PROFILE) {
            EditProfileScreen(
                appViewModel = appViewModel,
                onBack = { navController.popBackStack() },
                onSave = { navController.popBackStack() }
            )
        }
        composable(Routes.PAYMENT_METHODS) {
            PaymentMethodsScreen(onBack = { navController.popBackStack() })
        }
    }
}

@Composable
private fun MainShell(
    appViewModel: AppViewModel,
    rootNavController: NavHostController
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val mainNavController = rememberNavController()
    val backStackEntry by mainNavController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME

    val homeViewModel: HomeViewModel = viewModel()
    val notificationsViewModel: NotificationsViewModel = viewModel()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(260.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        UserAvatar(initials = appViewModel.currentUser.avatarInitials, size = 48.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = appViewModel.currentUser.fullName,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = appViewModel.currentUser.email,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                DrawerItem("Home", Icons.Default.Home, currentRoute == Routes.HOME) {
                    scope.launch { drawerState.close() }
                    mainNavController.navigate(Routes.HOME) { popUpTo(mainNavController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true }
                }
                DrawerItem("My Bookings", Icons.Default.Receipt, currentRoute == Routes.MY_BOOKINGS) {
                    scope.launch { drawerState.close() }
                    mainNavController.navigate(Routes.MY_BOOKINGS) { popUpTo(mainNavController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true }
                }
                DrawerItem("Favorites", Icons.Default.Favorite, currentRoute == Routes.FAVORITES) {
                    scope.launch { drawerState.close() }
                    mainNavController.navigate(Routes.FAVORITES) { popUpTo(mainNavController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true }
                }
                DrawerItem("Notifications", Icons.Default.Notifications, false) {
                    scope.launch { drawerState.close() }
                    rootNavController.navigate(Routes.NOTIFICATIONS)
                }
                DrawerItem("Settings", Icons.Default.Settings, false) {
                    scope.launch { drawerState.close() }
                    rootNavController.navigate(Routes.SETTINGS)
                }
                DrawerItem("Support", Icons.Default.Support, false) {
                    scope.launch { drawerState.close() }
                    rootNavController.navigate(Routes.HELP)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                DrawerItem("Logout", Icons.AutoMirrored.Filled.ExitToApp, false) {
                    scope.launch { drawerState.close() }
                    appViewModel.logout()
                    rootNavController.navigate(Routes.WELCOME) {
                        popUpTo(Routes.MAIN) { inclusive = true }
                    }
                }
            }
        }
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing.only(
                WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
            ),
            bottomBar = {
                if (currentRoute in bottomBarRoutes) {
                    CarHireBottomBar(
                        selectedRoute = currentRoute,
                        onNavigate = { route ->
                            mainNavController.navigate(route) {
                                popUpTo(mainNavController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        notificationBadge = notificationsViewModel.unreadCount
                    )
                }
            }
        ) { padding ->
            NavHost(
                navController = mainNavController,
                startDestination = Routes.HOME,
                modifier = Modifier.padding(padding)
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        viewModel = homeViewModel,
                        appViewModel = appViewModel,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onNavigateToNotifications = { rootNavController.navigate(Routes.NOTIFICATIONS) },
                        onNavigateToVehicleList = { category ->
                            appViewModel.updateVehicleListSearchQuery("")
                            rootNavController.navigate(Routes.vehicleList(category.name))
                        },
                        onNavigateToVehicleDetail = { id ->
                            rootNavController.navigate(Routes.vehicleDetail(id))
                        },
                        onNavigateToSearchResults = {
                            appViewModel.updateVehicleListSearchQuery(homeViewModel.searchQuery)
                            rootNavController.navigate(Routes.vehicleList(VehicleCategory.ALL.name))
                        }
                    )
                }
                composable(Routes.MY_BOOKINGS) {
                    MyBookingsScreen(viewModel = viewModel())
                }
                composable(Routes.FAVORITES) {
                    FavoritesScreen(
                        appViewModel = appViewModel,
                        onNavigateToDetail = { id -> rootNavController.navigate(Routes.vehicleDetail(id)) }
                    )
                }
                composable(Routes.PROFILE) {
                    ProfileScreen(
                        appViewModel = appViewModel,
                        onEditProfile = { rootNavController.navigate(Routes.EDIT_PROFILE) },
                        onPaymentMethods = { rootNavController.navigate(Routes.PAYMENT_METHODS) },
                        onNotifications = { rootNavController.navigate(Routes.NOTIFICATIONS) },
                        onHelp = { rootNavController.navigate(Routes.HELP) },
                        onSettings = { rootNavController.navigate(Routes.SETTINGS) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = { Text(label) },
        icon = { Icon(icon, contentDescription = label) },
        selected = selected,
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
    )
}
