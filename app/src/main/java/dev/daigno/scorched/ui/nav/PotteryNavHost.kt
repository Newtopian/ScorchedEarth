package dev.daigno.scorched.ui.nav

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.daigno.scorched.ui.gallery.GalleryScreen
import dev.daigno.scorched.ui.piece.AddEditPieceScreen
import dev.daigno.scorched.ui.piece.PieceDetailScreen
import dev.daigno.scorched.ui.series.EditSeriesScreen
import dev.daigno.scorched.ui.series.SeriesScreen

@Composable
fun PotteryNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = NavRoutes.GALLERY) {
        composable(NavRoutes.GALLERY) {
            GalleryScreen(
                onOpenSeries = { seriesId -> navController.navigate(NavRoutes.series(seriesId)) },
                onAddPiece = { navController.navigate(NavRoutes.newPieceIn(null)) }
            )
        }
        composable(
            NavRoutes.SERIES,
            arguments = listOf(navArgument("seriesId") { type = NavType.StringType })
        ) { backStackEntry ->
            val seriesId = backStackEntry.arguments?.getString("seriesId").orEmpty()
            SeriesScreen(
                seriesId = seriesId,
                onBack = { navController.popBackStack() },
                onOpenPiece = { pieceId -> navController.navigate(NavRoutes.piece(pieceId)) },
                onAddPieceToSeries = { id -> navController.navigate(NavRoutes.newPieceIn(id)) },
                onEditSeries = { id -> navController.navigate(NavRoutes.editSeries(id)) }
            )
        }
        composable(
            NavRoutes.EDIT_SERIES,
            arguments = listOf(navArgument("seriesId") { type = NavType.StringType })
        ) { backStackEntry ->
            val seriesId = backStackEntry.arguments?.getString("seriesId").orEmpty()
            EditSeriesScreen(
                seriesId = seriesId,
                onDone = { navController.popBackStack() },
                onDeleted = { navController.popBackStack(NavRoutes.GALLERY, inclusive = false) }
            )
        }
        composable(
            NavRoutes.PIECE,
            arguments = listOf(navArgument("pieceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val pieceId = backStackEntry.arguments?.getString("pieceId").orEmpty()
            PieceDetailScreen(
                pieceId = pieceId,
                onBack = { navController.popBackStack() },
                onEditPiece = { id -> navController.navigate(NavRoutes.editPiece(id)) }
            )
        }
        composable(
            NavRoutes.PIECE_FORM,
            arguments = listOf(
                navArgument("pieceId") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("seriesId") { type = NavType.StringType; nullable = true; defaultValue = null }
            )
        ) { backStackEntry ->
            val pieceId = backStackEntry.arguments?.getString("pieceId")
            val seriesId = backStackEntry.arguments?.getString("seriesId")?.takeIf { it.isNotBlank() }
            AddEditPieceScreen(
                pieceId = pieceId,
                presetSeriesId = seriesId,
                onDone = { savedPieceId ->
                    navController.popBackStack()
                    navController.navigate(NavRoutes.piece(savedPieceId)) { launchSingleTop = true }
                },
                onCancel = { navController.popBackStack() }
            )
        }
    }
}
