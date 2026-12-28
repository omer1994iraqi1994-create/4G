package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.engine.CarrierIntelligence
import com.example.domain.engine.DeviceCompatibilityEngine
import com.example.domain.model.AppLanguage
import com.example.domain.model.ThemePreference
import com.example.domain.model.VerificationStatus
import com.example.ui.MainUiState
import com.example.ui.components.AppCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.voLteColors
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LteThemeTokens

@Composable
fun SettingsScreen(
    state: MainUiState,
    strings: AppStrings,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeChange: (ThemePreference) -> Unit,
    onVoLteWarningToggle: (Boolean) -> Unit,
    onOpenVoLteSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LteThemeTokens.brand
    val isArabic = strings.isArabic
    val oem = state.oemProfile
    val settings = state.settings
    var selectedBrandKey by remember { mutableStateOf(oem.brandKey) }

    val guideProfile = remember(selectedBrandKey, oem) {
        if (selectedBrandKey == oem.brandKey) oem
        else DeviceCompatibilityEngine.evaluate(
            manufacturer = selectedBrandKey,
            brand = selectedBrandKey,
            model = "Device",
            androidRelease = oem.androidRelease,
            sdkInt = oem.sdkInt
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 700.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.deviceTitle, style = MaterialTheme.typography.headlineSmall)
        }

        // Detected OEM Compatibility
        item {
            AppCard(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)) {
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
                            Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text(
                                    text = "${oem.displayName} ${oem.model}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Android ${oem.androidRelease} (API ${oem.sdkInt})",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        StatusBadge(
                            text = if (oem.radioInfoAvailableNow) strings.directPathAvailable else strings.systemFallbackOnly,
                            color = if (oem.radioInfoAvailableNow) brand.success else brand.info,
                            containerColor = if (oem.radioInfoAvailableNow) brand.successContainer else brand.infoContainer
                        )
                    }

                    Text(strings.oemDirectoryTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DeviceCompatibilityEngine.supportedBrands().forEach { key ->
                            FilterChip(
                                selected = selectedBrandKey == key,
                                onClick = { selectedBrandKey = key },
                                label = { Text(key.replaceFirstChar { it.uppercase() }) },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("oem_chip_$key")
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${guideProfile.displayName} — ${strings.oemPathTitle}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isArabic) guideProfile.pathSummaryAr else guideProfile.pathSummaryEn,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isArabic) guideProfile.stepsToSelectLteAr else guideProfile.stepsToSelectLteEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (isArabic) guideProfile.restrictionNoteAr else guideProfile.restrictionNoteEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = brand.warning
                            )
                        }
                    }
                }
            }
        }

        // Language, Theme, and VoLTE Warning Toggle
        item {
            AppCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(strings.preferencesTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(strings.languageLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.language == AppLanguage.ARABIC,
                            onClick = { onLanguageChange(AppLanguage.ARABIC) },
                            label = { Text("العربية") },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("lang_arabic_chip")
                        )
                        FilterChip(
                            selected = settings.language == AppLanguage.ENGLISH,
                            onClick = { onLanguageChange(AppLanguage.ENGLISH) },
                            label = { Text("English") },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("lang_english_chip")
                        )
                    }

                    Text(strings.themeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.themePreference == ThemePreference.DARK,
                            onClick = { onThemeChange(ThemePreference.DARK) },
                            label = { Text(strings.themeDark) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("theme_dark_chip")
                        )
                        FilterChip(
                            selected = settings.themePreference == ThemePreference.LIGHT,
                            onClick = { onThemeChange(ThemePreference.LIGHT) },
                            label = { Text(strings.themeLight) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("theme_light_chip")
                        )
                        FilterChip(
                            selected = settings.themePreference == ThemePreference.SYSTEM,
                            onClick = { onThemeChange(ThemePreference.SYSTEM) },
                            label = { Text(strings.themeSystem) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("theme_system_chip")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.voLteDialogToggle, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                strings.voLteDialogToggleDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.showVoLteWarningBeforeLteOnly,
                            onCheckedChange = onVoLteWarningToggle,
                            modifier = Modifier.testTag("toggle_volte_warning")
                        )
                    }
                }
            }
        }

        // VoLTE Voice Protection & Carrier Notes
        item {
            val vo = state.voLteSafety
            val st = vo?.status ?: VerificationStatus.UNKNOWN
            val (fg, bg) = voLteColors(st)
            AppCard(borderColor = fg.copy(alpha = 0.35f)) {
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.PhoneInTalk, contentDescription = null, tint = fg)
                            Text(strings.voLteGuideTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        StatusBadge(strings.voLteStatusText(st), fg, bg)
                    }
                    if (vo != null) {
                        val (reachFg, reachBg) = voLteColors(vo.incomingCallsReachableStatus)
                        StatusBadge(
                            text = "${strings.incomingCallsLabel}: ${strings.callReachabilityText(vo.incomingCallsReachableStatus)}",
                            color = reachFg,
                            containerColor = reachBg
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                strings.phoneCheckLabel to vo.deviceVoLteStatus,
                                strings.simCheckLabel to vo.simVoLteStatus,
                                strings.carrierCheckLabel to vo.carrierVoLteStatus
                            ).forEach { (label, factorStatus) ->
                                val (ffg, fbg) = voLteColors(factorStatus)
                                StatusBadge(
                                    text = "$label: ${strings.shortCheckText(factorStatus)}",
                                    color = ffg,
                                    containerColor = fbg,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Text(
                            text = if (isArabic) vo.explanationAr else vo.explanationEn,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = if (isArabic) vo.dataDuringCallAr else vo.dataDuringCallEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenVoLteSettings,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(strings.openVoLteSettingsLabel)
                    }
                }
            }
        }

        item {
            Text(strings.carrierNotesTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(CarrierIntelligence.supportedIraqiCarriers(), key = { it.id }) { carrier ->
            AppCard {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isArabic) carrier.nameAr else carrier.nameEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isArabic) carrier.fallbackAdviceAr else carrier.fallbackAdviceEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Security, Privacy & Performance
        item {
            AppCard(borderColor = brand.success.copy(alpha = 0.35f)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = brand.success)
                        Text(strings.securityTitle, style = MaterialTheme.typography.titleMedium, color = brand.success, fontWeight = FontWeight.Bold)
                    }
                    listOf(
                        strings.securityPoint1,
                        strings.securityPoint2,
                        strings.securityPoint3,
                        strings.securityPoint4
                    ).forEach { pt ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = brand.success, modifier = Modifier.size(16.dp))
                            Text(pt, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}
