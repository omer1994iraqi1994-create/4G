package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.SimSlotInfo
import com.example.domain.model.VerificationStatus
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.LteThemeTokens
import com.example.ui.theme.SpaceGroteskFontFamily

/**
 * Iconic large green 3D-bevel SET 4G ONLY primary action button with smooth spring press animation.
 */
@Composable
fun Set4gOnlyHeroButton(
    label: String,
    hint: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LteThemeTokens.brand
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "set_4g_scale"
    )
    val pressOffset by animateDpAsState(
        targetValue = if (pressed) 5.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "set_4g_depth"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(102.dp)
                .scale(scale),
            contentAlignment = Alignment.Center
        ) {
            // Soft radial glow aura underneath
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .height(86.dp)
                    .offset(y = 8.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(brand.greenGlow.copy(alpha = if (brand.isDark) 0.24f else 0.20f))
            )

            // 3D beveled lower base lip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .offset(y = 6.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(brand.greenBevel)
            )

            // Main tactile button face
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .offset(y = pressOffset)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(brand.greenTop, brand.greenBottom)
                        )
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onClick()
                        }
                    )
                    .testTag("set_4g_only_button"),
                contentAlignment = Alignment.Center
            ) {
                // Subtle top specular highlight rim for 3D depth
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(3.dp)
                        .align(Alignment.TopCenter)
                        .offset(y = 2.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.35f))
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = label,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = label,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = Color.White,
                            letterSpacing = 0.6.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = hint,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.85f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SimSelectorCard(
    sim: SimSlotInfo,
    selected: Boolean,
    strings: AppStrings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LteThemeTokens.brand
    val borderColor = if (selected) brand.greenTop else MaterialTheme.colorScheme.outlineVariant
    val bgColor = if (selected) {
        if (brand.isDark) brand.successContainer.copy(alpha = 0.55f) else brand.successContainer.copy(alpha = 0.65f)
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }

    Surface(
        onClick = onClick,
        modifier = modifier
            .height(92.dp)
            .testTag("sim_card_${sim.slotIndex}"),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        tonalElevation = if (selected) 4.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SimCard,
                        contentDescription = "SIM ${sim.slotIndex + 1}",
                        tint = if (selected) brand.success else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "SIM ${sim.slotIndex + 1}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = brand.success,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = sim.carrierName.ifBlank { sim.displayName },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (sim.isDefaultData) {
                    StatusBadge(strings.defaultDataBadge, brand.info, brand.infoContainer)
                }
                if (sim.isDefaultVoice) {
                    StatusBadge(strings.defaultVoiceBadge, brand.success, brand.successContainer)
                }
            }
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    color: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        content()
    }
}

@Composable
fun voLteColors(status: VerificationStatus): Pair<Color, Color> {
    val brand = LteThemeTokens.brand
    return when (status) {
        VerificationStatus.VERIFIED_ACTIVE -> brand.success to brand.successContainer
        VerificationStatus.VERIFIED_INACTIVE,
        VerificationStatus.UNSUPPORTED -> brand.danger to brand.dangerContainer
        VerificationStatus.SUPPORTED_UNVERIFIED,
        VerificationStatus.PERMISSION_REQUIRED,
        VerificationStatus.SYSTEM_RESTRICTED,
        VerificationStatus.UNKNOWN -> brand.warning to brand.warningContainer
    }
}

@Composable
fun CallProtectionCard(
    voLte: com.example.domain.model.VoLteSafetyStatus,
    strings: AppStrings,
    onOpenSafeMode: () -> Unit,
    onOpenVoLteSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LteThemeTokens.brand
    val isArabic = strings.isArabic
    val (reachFg, reachBg) = voLteColors(voLte.incomingCallsReachableStatus)

    AppCard(
        modifier = modifier.testTag("call_protection_card"),
        borderColor = reachFg.copy(alpha = 0.45f)
    ) {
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneInTalk,
                        contentDescription = strings.callProtectionTitle,
                        tint = reachFg,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.callProtectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Honest Incoming Call Reachability Status
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = reachBg.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, reachFg.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.incomingCallsLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = strings.callReachabilityText(voLte.incomingCallsReachableStatus),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = reachFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 3-Factor VoLTE Verification Strip: Phone • SIM • Carrier
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FactorCheckTile(strings.phoneCheckLabel, voLte.deviceVoLteStatus, strings, Modifier.weight(1f))
                FactorCheckTile(strings.simCheckLabel, voLte.simVoLteStatus, strings, Modifier.weight(1f))
                FactorCheckTile(strings.carrierCheckLabel, voLte.carrierVoLteStatus, strings, Modifier.weight(1f))
            }

            Text(
                text = if (isArabic) voLte.explanationAr else voLte.explanationEn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // 4G Data during incoming call note
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = strings.dataDuringCallLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isArabic) voLte.dataDuringCallAr else voLte.dataDuringCallEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Recommended compatible mode action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onOpenSafeMode,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("open_recommended_safe_mode_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (voLte.canSafelyUseLteOnly) brand.greenBottom else MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "${voLte.recommendedModeId.systemMenuLabel}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onOpenVoLteSettings,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("card_open_volte_settings"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.openVoLteSettingsLabel, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun FactorCheckTile(
    label: String,
    status: VerificationStatus,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val (fg, bg) = voLteColors(status)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bg.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = strings.shortCheckText(status),
                style = MaterialTheme.typography.labelLarge,
                color = fg,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun VoLteSafetyDialog(
    voLte: com.example.domain.model.VoLteSafetyStatus?,
    strings: AppStrings,
    onContinue: () -> Unit,
    onChooseSafeMode: () -> Unit,
    onOpenVoLteSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val brand = LteThemeTokens.brand
    val safeLabel = voLte?.recommendedModeId?.takeUnless { it == com.example.domain.model.NetworkModeId.LTE_ONLY }?.systemMenuLabel
        ?: "LTE/GSM/WCDMA"

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = strings.voLteWarningTitle,
                tint = brand.warning,
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(
                text = strings.voLteWarningTitle,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.voLteWarningBody,
                    style = MaterialTheme.typography.bodyMedium
                )
                if (voLte != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FactorCheckTile(strings.phoneCheckLabel, voLte.deviceVoLteStatus, strings, Modifier.weight(1f))
                        FactorCheckTile(strings.simCheckLabel, voLte.simVoLteStatus, strings, Modifier.weight(1f))
                        FactorCheckTile(strings.carrierCheckLabel, voLte.carrierVoLteStatus, strings, Modifier.weight(1f))
                    }
                }
                Button(
                    onClick = onChooseSafeMode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("dialog_choose_safe_mode"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("${strings.chooseSafeMode} ($safeLabel)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onOpenVoLteSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("dialog_open_volte_settings"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.PhoneInTalk, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.openSimVoLte, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onContinue,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("dialog_continue_lte_only")
            ) {
                Text(strings.continueToSettings, color = brand.warning)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}
