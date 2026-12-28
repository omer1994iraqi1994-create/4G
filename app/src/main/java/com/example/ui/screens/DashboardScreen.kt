package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsCell
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.model.LaunchOutcomeType
import com.example.domain.model.VerificationStatus
import com.example.ui.MainUiState
import com.example.ui.components.AppCard
import com.example.ui.components.CallProtectionCard
import com.example.ui.components.Set4gOnlyHeroButton
import com.example.ui.components.SimSelectorCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.voLteColors
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LteThemeTokens

@Composable
fun DashboardScreen(
    state: MainUiState,
    strings: AppStrings,
    onSet4gOnlyClick: () -> Unit,
    onOpenSafeMode: () -> Unit,
    onSelectSim: (Int) -> Unit,
    onOpenPhoneInfo: () -> Unit,
    onOpenMobileSettings: () -> Unit,
    onOpenVoLteSettings: () -> Unit,
    onRefresh: () -> Unit,
    onRequestPhonePermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LteThemeTokens.brand
    val isArabic = strings.isArabic
    val snap = state.snapshot
    val voLte = state.voLteSafety
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_telemetry_mesh_1798455511630)
    } else null

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Royal Blue Gradient Hero with big 3D green SET 4G ONLY button
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color.Transparent,
                    shadowElevation = 8.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(28.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(brand.heroTop, brand.heroBottom)
                                )
                            )
                    ) {
                        AsyncImage(
                            model = R.drawable.img_telemetry_mesh_1798455511630,
                            contentDescription = strings.appTitle,
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            alpha = 0.24f,
                            modifier = Modifier.matchParentSize()
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.White.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CellTower,
                                            contentDescription = strings.appTitle,
                                            tint = Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = strings.appTitle,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = strings.appSubtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.80f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = onRefresh,
                                    modifier = Modifier.testTag("home_refresh_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = strings.refreshLabel,
                                        tint = Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Key device badges row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HeroStatusPill(
                                    label = state.oemProfile.displayName,
                                    icon = Icons.Rounded.PhoneAndroid,
                                    modifier = Modifier.weight(1f)
                                )
                                HeroStatusPill(
                                    label = if (snap.currentNetworkLabel.isNotBlank()) snap.currentNetworkLabel else "Android ${state.oemProfile.androidRelease}",
                                    icon = Icons.Rounded.CellTower,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(22.dp))

                            // THE ICONIC GREEN 3D SET 4G ONLY BUTTON
                            Set4gOnlyHeroButton(
                                label = strings.set4gOnly,
                                hint = strings.set4gOnlyHint,
                                onClick = onSet4gOnlyClick
                            )

                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }

            // Honest Last Action Outcome Banner
            item {
                AnimatedVisibility(
                    visible = state.lastOutcome != null,
                    enter = fadeIn() + expandVertically()
                ) {
                    val outcome = state.lastOutcome ?: return@AnimatedVisibility
                    val accent = when (outcome.type) {
                        LaunchOutcomeType.OPENED_RADIO_INFO -> brand.success
                        LaunchOutcomeType.FAILED_NO_HANDLER -> brand.danger
                        else -> brand.info
                    }
                    val bg = when (outcome.type) {
                        LaunchOutcomeType.OPENED_RADIO_INFO -> brand.successContainer
                        LaunchOutcomeType.FAILED_NO_HANDLER -> brand.dangerContainer
                        else -> brand.infoContainer
                    }
                    AppCard(
                        borderColor = accent.copy(alpha = 0.45f),
                        containerColor = bg.copy(alpha = 0.55f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = strings.lastActionTitle,
                                tint = accent,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (isArabic) outcome.titleAr else outcome.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = accent
                                )
                                Text(
                                    text = "${outcome.targetSimLabel} • ${outcome.targetModeLabel}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isArabic) outcome.detailAr else outcome.detailEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Dual-SIM Selector (handles Single-SIM gracefully too!)
            item {
                AppCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SimCard,
                                    contentDescription = strings.simSelectorTitle,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = strings.simSelectorTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (state.selectedSim != null) {
                                StatusBadge(
                                    text = "SIM ${state.selectedSim.slotIndex + 1}",
                                    color = brand.success,
                                    containerColor = brand.successContainer
                                )
                            }
                        }

                        if (!snap.hasPhoneStatePermission) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = null,
                                        tint = brand.info
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = strings.permissionExplainTitle,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = strings.permissionExplainBody,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Button(
                                        onClick = onRequestPhonePermission,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("grant_phone_state_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(strings.grantPermission)
                                    }
                                }
                            }
                        } else if (snap.sims.isEmpty()) {
                            // Still offer explicit SIM 1 / SIM 2 index selection on emulators/unreadable SIM slots
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FallbackSlotCard(
                                    slotIndex = 0,
                                    selected = state.settings.selectedSimSlotIndex == 0,
                                    onClick = { onSelectSim(0) },
                                    modifier = Modifier.weight(1f)
                                )
                                FallbackSlotCard(
                                    slotIndex = 1,
                                    selected = state.settings.selectedSimSlotIndex == 1,
                                    onClick = { onSelectSim(1) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else if (snap.sims.size == 1) {
                            SimSelectorCard(
                                sim = snap.sims.first(),
                                selected = true,
                                strings = strings,
                                onClick = { onSelectSim(snap.sims.first().slotIndex) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = strings.singleSimNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                snap.sims.take(2).forEach { sim ->
                                    SimSelectorCard(
                                        sim = sim,
                                        selected = state.selectedSim?.slotIndex == sim.slotIndex,
                                        strings = strings,
                                        onClick = { onSelectSim(sim.slotIndex) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Incoming Call Protection Card (3-Factor Phone / SIM / Carrier VoLTE check)
            if (voLte != null) {
                item {
                    CallProtectionCard(
                        voLte = voLte,
                        strings = strings,
                        onOpenSafeMode = onOpenSafeMode,
                        onOpenVoLteSettings = onOpenVoLteSettings
                    )
                }
            }

            // Honest Status Row: VoLTE & Launch Path
            item {
                val voStatus = voLte?.status ?: VerificationStatus.UNKNOWN
                val (vFg, vBg) = voLteColors(voStatus)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatusInfoTile(
                        label = strings.voLteStatusTitle,
                        value = strings.voLteStatusText(voStatus),
                        icon = Icons.Rounded.PhoneInTalk,
                        accent = vFg,
                        container = vBg.copy(alpha = 0.55f),
                        modifier = Modifier.weight(1f)
                    )
                    StatusInfoTile(
                        label = strings.radioInfoAvailableLabel,
                        value = if (state.oemProfile.radioInfoAvailableNow) strings.directPathAvailable else strings.systemFallbackOnly,
                        icon = Icons.Rounded.Tune,
                        accent = if (state.oemProfile.radioInfoAvailableNow) brand.success else brand.info,
                        container = if (state.oemProfile.radioInfoAvailableNow) brand.successContainer.copy(alpha = 0.5f) else brand.infoContainer.copy(alpha = 0.5f),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Quick System Shortcuts
            item {
                Text(
                    text = strings.quickActionsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickShortcutButton(
                        label = strings.openPhoneInfoLabel,
                        icon = Icons.Rounded.CellTower,
                        onClick = onOpenPhoneInfo,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_phone_info")
                    )
                    QuickShortcutButton(
                        label = strings.openMobileSettingsLabel,
                        icon = Icons.Rounded.SettingsCell,
                        onClick = onOpenMobileSettings,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_mobile_settings")
                    )
                    QuickShortcutButton(
                        label = strings.openVoLteSettingsLabel,
                        icon = Icons.Rounded.PhoneInTalk,
                        onClick = onOpenVoLteSettings,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_volte_settings")
                    )
                }
            }

            // Transparency note
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.honestyNote,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun HeroStatusPill(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatusInfoTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    container: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = container,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(16.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickShortcutButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(78.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FallbackSlotCard(
    slotIndex: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LteThemeTokens.brand
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(64.dp)
            .testTag("sim_card_$slotIndex"),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) brand.successContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) brand.greenTop else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.SimCard,
                contentDescription = "SIM ${slotIndex + 1}",
                tint = if (selected) brand.success else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "SIM ${slotIndex + 1}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
