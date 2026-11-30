package com.seteditplus

import android.os.Build
import android.os.Bundle
import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.seteditplus.data.ThemeMode
import com.seteditplus.ui.screens.MainScreen
import com.seteditplus.ui.screens.PermissionScreen
import com.seteditplus.ui.screens.SettingsDialog
import com.seteditplus.ui.screens.SnapshotsScreen
import com.seteditplus.ui.theme.SetEditPlusTheme
import com.seteditplus.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        setContent {
            val themeMode by viewModel.themeMode
            val systemDark = isSystemInDarkTheme()

            val isDark = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK, ThemeMode.OLED -> true
                ThemeMode.SYSTEM -> systemDark
            }

            val isOled = themeMode == ThemeMode.OLED

            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                )
            }

            SetEditPlusTheme(darkTheme = isDark, oledTheme = isOled) {
                val isPermissionGranted by viewModel.isPermissionGranted
                var showSettings by remember { mutableStateOf(false) }

                AnimatedContent(
                    targetState = isPermissionGranted,
                    transitionSpec = {
                        (fadeIn(tween(400)) + scaleIn(
                            initialScale = 0.92f,
                            animationSpec = tween(400)
                        )).togetherWith(
                            fadeOut(tween(300))
                        )
                    },
                    label = "screenTransition"
                ) { granted ->
                    if (granted) {
                        val navController = rememberNavController()
                        NavHost(
                            navController = navController,
                            startDestination = "editor",
                            enterTransition = {
                                fadeIn(tween(240)) + slideInHorizontally(tween(280)) { it / 8 }
                            },
                            exitTransition = { fadeOut(tween(200)) },
                            popEnterTransition = { fadeIn(tween(240)) + scaleIn(tween(280), 0.97f) },
                            popExitTransition = {
                                fadeOut(tween(240)) + slideOutHorizontally(tween(280)) { it / 8 }
                            },
                            predictivePopEnterTransition = {
                                fadeIn(tween(300)) + scaleIn(tween(300), 0.96f)
                            },
                            predictivePopExitTransition = { swipeEdge ->
                                fadeOut(tween(300)) +
                                    scaleOut(tween(300), targetScale = 0.92f) +
                                    slideOutHorizontally(tween(300)) { width ->
                                        if (swipeEdge == BackEventCompat.EDGE_LEFT) width / 5 else -width / 5
                                    }
                            }
                        ) {
                            composable("editor") {
                                MainScreen(
                                    viewModel = viewModel,
                                    onNavigateToSettings = { showSettings = true },
                                    onNavigateToSnapshots = {
                                        navController.navigate("snapshots") { launchSingleTop = true }
                                    }
                                )
                            }
                            composable("snapshots") {
                                SnapshotsScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                        }
                    } else {
                        PermissionScreen(
                            viewModel = viewModel,
                            onPermissionGranted = { /* AnimatedContent handles transition */ }
                        )
                    }
                }

                if (showSettings) {
                    SettingsDialog(
                        viewModel = viewModel,
                        onDismiss = { showSettings = false }
                    )
                }
            }
        }
    }
}
