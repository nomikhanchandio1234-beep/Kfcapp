package com.nadeem.kfcapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nadeem.kfcapp.KFCApplication
import com.nadeem.kfcapp.ui.screens.address.AddAddressMapScreen
import com.nadeem.kfcapp.ui.screens.address.AddressListScreen
import com.nadeem.kfcapp.ui.screens.auth.LoginScreen
import com.nadeem.kfcapp.ui.screens.auth.SignupScreen
import com.nadeem.kfcapp.ui.screens.cart.CartScreen
import com.nadeem.kfcapp.ui.screens.checkout.CheckoutScreen
import com.nadeem.kfcapp.ui.screens.checkout.OrderSuccessScreen
import com.nadeem.kfcapp.ui.screens.details.ItemDetailsScreen
import com.nadeem.kfcapp.ui.screens.menu.MenuScreen
import com.nadeem.kfcapp.ui.screens.splash.SplashScreen
import com.nadeem.kfcapp.viewmodel.AddressViewModel
import com.nadeem.kfcapp.viewmodel.AuthViewModel
import com.nadeem.kfcapp.viewmodel.CartViewModel

object Routes {
    const val SPLASH = "splash"
    const val MENU = "menu"
    const val DETAILS = "details/{itemId}"
    const val CART = "cart"
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val CHECKOUT = "checkout"
    const val SUCCESS = "success"
    const val ADDRESS_LIST = "addresses?selectMode={selectMode}"
    const val ADDRESS_EDIT = "addresses/edit?id={id}"

    fun details(itemId: Int) = "details/$itemId"
    fun addressList(selectMode: Boolean) = "addresses?selectMode=$selectMode"
    fun addressEdit(id: Int? = null) = if (id == null) "addresses/edit?id=-1" else "addresses/edit?id=$id"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val app = LocalContext.current.applicationContext as KFCApplication
    val cartViewModel: CartViewModel = viewModel(
        factory = CartViewModel.Factory(app.cartRepository)
    )
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(app.userRepository)
    )
    val addressViewModel: AddressViewModel = viewModel(
        factory = AddressViewModel.Factory(app.addressRepository)
    )

    val currentUser by authViewModel.currentUser.collectAsState()
    LaunchedEffect(currentUser?.id) {
        addressViewModel.setUser(currentUser?.id)
    }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(onTimeout = {
                navController.navigate(Routes.MENU) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }
        composable(Routes.MENU) {
            MenuScreen(
                cartViewModel = cartViewModel,
                authViewModel = authViewModel,
                addressViewModel = addressViewModel,
                onItemClick = { itemId -> navController.navigate(Routes.details(itemId)) },
                onCartClick = { navController.navigate(Routes.CART) },
                onLoginClick = { navController.navigate(Routes.LOGIN) },
                onMyAddressesClick = { navController.navigate(Routes.addressList(false)) }
            )
        }
        composable(
            route = Routes.DETAILS,
            arguments = listOf(navArgument("itemId") { type = NavType.IntType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getInt("itemId") ?: 0
            ItemDetailsScreen(
                itemId = itemId,
                cartViewModel = cartViewModel,
                onBack = { navController.popBackStack() },
                onCartClick = { navController.navigate(Routes.CART) }
            )
        }
        composable(Routes.CART) {
            CartScreen(
                cartViewModel = cartViewModel,
                onBack = { navController.popBackStack() },
                onCheckout = {
                    if (authViewModel.isLoggedIn) {
                        navController.navigate(Routes.CHECKOUT)
                    } else {
                        navController.navigate(Routes.LOGIN)
                    }
                }
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onLoginSuccess = {
                    val routedFromCart = navController.previousBackStackEntry
                        ?.destination?.route == Routes.CART
                    if (routedFromCart) {
                        navController.navigate(Routes.CHECKOUT) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    } else {
                        navController.popBackStack()
                    }
                },
                onNavigateToSignup = {
                    navController.navigate(Routes.SIGNUP) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.SIGNUP) {
            SignupScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onSignupSuccess = {
                    val cameFromCart = navController.previousBackStackEntry
                        ?.destination?.route == Routes.CART
                    if (cameFromCart) {
                        navController.navigate(Routes.CHECKOUT) {
                            popUpTo(Routes.SIGNUP) { inclusive = true }
                        }
                    } else {
                        navController.popBackStack()
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SIGNUP) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.CHECKOUT) {
            CheckoutScreen(
                cartViewModel = cartViewModel,
                authViewModel = authViewModel,
                addressViewModel = addressViewModel,
                onBack = { navController.popBackStack() },
                onChangeAddress = { navController.navigate(Routes.addressList(true)) },
                onAddAddress = { navController.navigate(Routes.addressEdit(null)) },
                onOrderPlaced = {
                    navController.navigate(Routes.SUCCESS) {
                        popUpTo(Routes.MENU)
                    }
                }
            )
        }
        composable(Routes.SUCCESS) {
            OrderSuccessScreen(
                onBackToMenu = {
                    navController.navigate(Routes.MENU) {
                        popUpTo(Routes.MENU) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = Routes.ADDRESS_LIST,
            arguments = listOf(navArgument("selectMode") {
                type = NavType.BoolType
                defaultValue = false
            })
        ) { backStackEntry ->
            val selectMode = backStackEntry.arguments?.getBoolean("selectMode") ?: false
            AddressListScreen(
                addressViewModel = addressViewModel,
                selectMode = selectMode,
                onBack = { navController.popBackStack() },
                onAddNew = { navController.navigate(Routes.addressEdit(null)) },
                onEdit = { id -> navController.navigate(Routes.addressEdit(id)) },
                onAddressSelected = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.ADDRESS_EDIT,
            arguments = listOf(navArgument("id") {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { backStackEntry ->
            val idArg = backStackEntry.arguments?.getInt("id") ?: -1
            AddAddressMapScreen(
                addressViewModel = addressViewModel,
                authViewModel = authViewModel,
                editingAddressId = if (idArg == -1) null else idArg,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
