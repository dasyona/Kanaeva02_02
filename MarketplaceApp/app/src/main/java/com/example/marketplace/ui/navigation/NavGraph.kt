package com.example.marketplace.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.marketplace.data.ProductRepository
import com.example.marketplace.ui.screens.DetailScreen
import com.example.marketplace.ui.screens.ListScreen

object Routes {
    const val LIST = "catalog"
    const val DETAIL = "product/{productId}"

    fun detail(productId: String): String = "product/$productId"
}

@Composable
fun MarketplaceNavGraph(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.LIST
    ) {
        composable(route = Routes.LIST) {
            ListScreen(
                products = ProductRepository.products,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onProductClick = { product ->
                    navController.navigate(Routes.detail(product.id))
                }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId").orEmpty()
            DetailScreen(
                product = ProductRepository.getById(productId),
                onBack = { navController.popBackStack() }
            )
        }
    }
}
