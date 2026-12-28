package com.example.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.model.NetworkModeId
import com.example.ui.components.VoLteSafetyDialog
import com.example.ui.i18n.AppStrings
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ModesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AutoForceXTheme

private data class TabItem(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@Composable
fun AutoForceRoot(
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = AppStrings.forLanguage(state.settings.language)
    val layoutDir = if (state.settings.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    var activeTab by rememberSaveable { mutableStateOf(MainTab.HOME) }

    // Refresh SIM / network state smoothly whenever user returns from system settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val phonePermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refresh()
    }

    val tabs = listOf(
        TabItem(MainTab.HOME, strings.navHome, Icons.Rounded.Bolt, Icons.Outlined.Bolt, "nav_home"),
        TabItem(MainTab.MODES, strings.navModes, Icons.Rounded.Tune, Icons.Outlined.Tune, "nav_modes"),
        TabItem(MainTab.DEVICE, strings.navDevice, Icons.Rounded.PhoneAndroid, Icons.Outlined.PhoneAndroid, "nav_device")
    )

    AutoForceXTheme(preference = state.settings.themePreference) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            if (state.pendingVoLteConfirmMode != null) {
                VoLteSafetyDialog(
                    voLte = state.voLteSafety,
                    strings = strings,
                    onContinue = { viewModel.confirmPendingVoLteLaunch(context) },
                    onChooseSafeMode = { viewModel.pickSafeModeInstead(context) },
                    onOpenVoLteSettings = { viewModel.openSimAndVoLteSettings(context) },
                    onDismiss = { viewModel.dismissVoLteWarning() }
                )
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                tabs.forEach { item ->
                                    val selected = activeTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { activeTab = item.tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = { Text(item.label, maxLines = 1) },
                                        modifier = Modifier.testTag(item.tag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                tabs.forEach { item ->
                                    val selected = activeTab == item.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { activeTab = item.tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = { Text(item.label, maxLines = 1) },
                                        modifier = Modifier.testTag(item.tag)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Crossfade(
                                targetState = activeTab,
                                label = "main_tab_crossfade"
                            ) { tab ->
                                when (tab) {
                                    MainTab.HOME -> DashboardScreen(
                                        state = state,
                                        strings = strings,
                                        onSet4gOnlyClick = { viewModel.onModeActionClicked(context, NetworkModeId.LTE_ONLY) },
                                        onOpenSafeMode = { viewModel.openRecommendedSafeMode(context) },
                                        onSelectSim = { viewModel.selectSimSlot(it) },
                                        onOpenPhoneInfo = { viewModel.openPhoneInfoDirect(context) },
                                        onOpenMobileSettings = { viewModel.openMobileNetworkSettingsOnly(context) },
                                        onOpenVoLteSettings = { viewModel.openSimAndVoLteSettings(context) },
                                        onRefresh = { viewModel.refresh() },
                                        onRequestPhonePermission = { phonePermLauncher.launch(Manifest.permission.READ_PHONE_STATE) }
                                    )
                                    MainTab.MODES -> ModesScreen(
                                        state = state,
                                        strings = strings,
                                        onModeClick = { viewModel.onModeActionClicked(context, it) }
                                    )
                                    MainTab.DEVICE -> SettingsScreen(
                                        state = state,
                                        strings = strings,
                                        onLanguageChange = { viewModel.setLanguage(it) },
                                        onThemeChange = { viewModel.setThemePreference(it) },
                                        onVoLteWarningToggle = { viewModel.setShowVoLteWarning(it) },
                                        onOpenVoLteSettings = { viewModel.openSimAndVoLteSettings(context) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
