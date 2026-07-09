package com.personal.phonemanager.ui.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.personal.phonemanager.ui.calllog.CallLogScreen
import com.personal.phonemanager.ui.components.LoadingState
import com.personal.phonemanager.ui.consent.ConsentScreen
import com.personal.phonemanager.ui.recorder.RecordingsScreen
import com.personal.phonemanager.ui.settings.SettingsScreen
import com.personal.phonemanager.ui.sms.SmsScreen
import com.personal.phonemanager.util.Permissions

private enum class Dest(val route: String, val label: String, val icon: ImageVector) {
    Calls("calls", "Calls", Icons.Filled.Call),
    Messages("messages", "Messages", Icons.AutoMirrored.Filled.Message),
    Recordings("recordings", "Recordings", Icons.Filled.Mic),
    Settings("settings", "Settings", Icons.Filled.Settings)
}

@Composable
fun AppRoot(rootViewModel: RootViewModel = viewModel()) {
    val consent by rootViewModel.consentAccepted.collectAsStateWithLifecycle()

    when (consent) {
        null -> LoadingState()
        false -> ConsentScreen(onAgree = { rootViewModel.acceptConsent() })
        true -> MainScaffold()
    }
}

@Composable
private fun MainScaffold() {
    val context = LocalContext.current
    val navController = rememberNavController()

    // Request all runtime permissions up front (each rationale is explained on the consent
    // screen and in Settings). Screens still fail soft if the user declines a specific one.
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* results handled implicitly: screens re-query on next load */ }

    LaunchedEffect(Unit) {
        val missing = Permissions.missing(context).map { it.permission }
        if (missing.isNotEmpty()) permissionLauncher.launch(missing.toTypedArray())
    }

    Scaffold(
        bottomBar = {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentDest = backStackEntry?.destination
            NavigationBar {
                Dest.entries.forEach { dest ->
                    NavigationBarItem(
                        selected = currentDest?.hierarchy?.any { it.route == dest.route } == true,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                        label = { Text(dest.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding)) {
            NavHost(navController = navController, startDestination = Dest.Calls.route) {
                composable(Dest.Calls.route) { CallLogScreen() }
                composable(Dest.Messages.route) { SmsScreen() }
                composable(Dest.Recordings.route) { RecordingsScreen() }
                composable(Dest.Settings.route) { SettingsScreen() }
            }
        }
    }
}
