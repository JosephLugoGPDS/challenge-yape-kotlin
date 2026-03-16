package com.yape.docvault.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.yape.docvault.app.presentation.documentdetail.DocumentDetailScreen
import com.yape.docvault.app.presentation.documentlist.DocumentListScreen

@Composable
fun DocVaultNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            DocumentListScreen(onDocumentClick = { id -> navController.navigate("detail/$id") })
        }
        composable(
            route = "detail/{documentId}",
            arguments = listOf(navArgument("documentId") { type = NavType.StringType }),
        ) { backStackEntry ->
            DocumentDetailScreen(
                onBack = { navController.popBackStack() },
                onDocumentRemoved = { navController.popBackStack() },
                viewModelStoreOwner = backStackEntry,
            )
        }
    }
}
