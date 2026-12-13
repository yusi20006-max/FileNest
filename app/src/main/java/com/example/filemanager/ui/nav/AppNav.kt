package com.example.filemanager.ui.nav

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.filemanager.ui.about.AboutScreen
import com.example.filemanager.ui.editor.EditorScreen
import com.example.filemanager.ui.media.MediaPlayerScreen
import com.example.filemanager.ui.saf.SafScreen
import com.example.filemanager.ui.screen.FileListScreen
import com.example.filemanager.ui.screen.PreviewScreen
import com.example.filemanager.ui.settings.SettingsScreen
import com.example.filemanager.util.FileKind
import com.example.filemanager.util.MimeTypes

@Composable
fun AppNav() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "main") {
        composable("main") {
            FileListScreen(
                onOpenFile = { path ->
                    val encoded = Uri.encode(path)
                    val kind = MimeTypes.kind(path)
                    when {
                        MimeTypes.isTextFile(path) -> nav.navigate("editor/$encoded")
                        kind == FileKind.VIDEO || kind == FileKind.AUDIO ->
                            nav.navigate("media/$encoded")
                        else -> nav.navigate("preview/$encoded")
                    }
                },
                onOpenSaf = { nav.navigate("saf") },
                onOpenSettings = { nav.navigate("settings") }
            )
        }
        composable(
            route = "preview/{path}",
            arguments = listOf(navArgument("path") { type = NavType.StringType })
        ) { backStackEntry ->
            val path = backStackEntry.arguments?.getString("path").orEmpty()
            PreviewScreen(path = path, onBack = { nav.popBackStack() })
        }
        composable(
            route = "editor/{path}",
            arguments = listOf(navArgument("path") { type = NavType.StringType })
        ) { backStackEntry ->
            val path = backStackEntry.arguments?.getString("path").orEmpty()
            EditorScreen(path = path, onBack = { nav.popBackStack() })
        }
        composable(
            route = "media/{path}",
            arguments = listOf(navArgument("path") { type = NavType.StringType })
        ) { backStackEntry ->
            val path = backStackEntry.arguments?.getString("path").orEmpty()
            MediaPlayerScreen(path = path, onBack = { nav.popBackStack() })
        }
        composable("saf") {
            SafScreen(onBack = { nav.popBackStack() })
        }
        composable("settings") {
            SettingsScreen(
                onBack = { nav.popBackStack() },
                onOpenAbout = { nav.navigate("about") }
            )
        }
        composable("about") {
            AboutScreen(onBack = { nav.popBackStack() })
        }
    }
}
