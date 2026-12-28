package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.NetworkModeId
import com.example.domain.model.NetworkModeOption
import com.example.ui.MainUiState
import com.example.ui.components.AppCard
import com.example.ui.components.StatusBadge
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LteThemeTokens

@Composable
fun ModesScreen(
    state: MainUiState,
    strings: AppStrings,
    onModeClick: (NetworkModeId) -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LteThemeTokens.brand
    val isArabic = strings.isArabic
    val supported = state.modes.filter { it.isSupportedOnDevice }
    val unsupported = state.modes.filterNot { it.isSupportedOnDevice }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 700.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(strings.modesTitle, style = MaterialTheme.typography.headlineSmall)
                Text(
                    strings.modesSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Selected SIM Reminder Chip
        item {
            val simText = state.selectedSim?.let { "SIM ${it.slotIndex + 1} • ${it.carrierName}" }
                ?: "SIM ${state.settings.selectedSimSlotIndex + 1}"
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = brand.infoContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, brand.info.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.SimCard, contentDescription = null, tint = brand.info, modifier = Modifier.size(18.dp))
                    Text(
                        text = "${strings.selectedSimReminder} $simText",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (!state.snapshot.hasTelephonyHardware) {
            item {
                AppCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Block, contentDescription = null, tint = brand.warning, modifier = Modifier.size(34.dp))
                        Text(strings.noHardwareMessage, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        } else {
            item {
                Text(
                    text = strings.supportedModesHeader,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            items(supported, key = { it.id.name }) { mode ->
                val isRecommended = state.voLteSafety?.recommendedModeId == mode.id
                SupportedModeCard(
                    mode = mode,
                    isRecommended = isRecommended,
                    strings = strings,
                    isArabic = isArabic,
                    onClick = { onModeClick(mode.id) }
                )
            }

            if (unsupported.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.unsupportedModesHeader,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(unsupported, key = { "unsupported_${it.id.name}" }) { mode ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Block,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) mode.titleAr else mode.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = (if (isArabic) mode.unsupportedReasonAr else mode.unsupportedReasonEn).orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun SupportedModeCard(
    mode: NetworkModeOption,
    isRecommended: Boolean,
    strings: AppStrings,
    isArabic: Boolean,
    onClick: () -> Unit
) {
    val brand = LteThemeTokens.brand
    val isLteOnly = mode.id == NetworkModeId.LTE_ONLY
    val accent = when {
        isRecommended && !isLteOnly -> brand.success
        isLteOnly -> brand.greenTop
        mode.id == NetworkModeId.AUTOMATIC -> brand.info
        else -> MaterialTheme.colorScheme.primary
    }
    val icon = when {
        isLteOnly -> Icons.Rounded.Bolt
        mode.id == NetworkModeId.AUTOMATIC -> Icons.Rounded.AutoMode
        else -> Icons.Rounded.CellTower
    }

    AppCard(borderColor = accent.copy(alpha = if (isRecommended || isLteOnly) 0.6f else 0.25f)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                    Text(
                        text = if (isArabic) mode.titleAr else mode.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(
                    text = when {
                        isRecommended -> strings.recommendedBadge
                        mode.requiresVoLteForCalls -> strings.requiresVoLteBadge
                        else -> strings.callSafeBadge
                    },
                    color = when {
                        isRecommended -> brand.success
                        mode.requiresVoLteForCalls -> brand.warning
                        else -> brand.info
                    },
                    containerColor = when {
                        isRecommended -> brand.successContainer
                        mode.requiresVoLteForCalls -> brand.warningContainer
                        else -> brand.infoContainer
                    }
                )
            }

            Text(
                text = if (isArabic) mode.subtitleAr else mode.subtitleEn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = mode.systemDropdownHint,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLteOnly) brand.greenBottom else MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("mode_button_${mode.id.name.lowercase()}")
                ) {
                    if (mode.requiresVoLteForCalls) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, modifier = Modifier.size(16.dp))
                    } else {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.openInSystemButton)
                }
            }
        }
    }
}
