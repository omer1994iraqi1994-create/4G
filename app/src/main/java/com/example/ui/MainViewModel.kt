package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.example.AutoForceApp
import com.example.domain.engine.DeviceCompatibilityEngine
import com.example.domain.engine.NetworkModesEngine
import com.example.domain.engine.VoiceCallProtectionEngine
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppSettings
import com.example.domain.model.DeviceSnapshot
import com.example.domain.model.LaunchOutcome
import com.example.domain.model.NetworkModeId
import com.example.domain.model.NetworkModeOption
import com.example.domain.model.OemCompatibilityProfile
import com.example.domain.model.SimSlotInfo
import com.example.domain.model.ThemePreference
import com.example.domain.model.VoLteSafetyStatus
import com.example.platform.SystemSettingsLauncher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class MainTab {
    HOME,
    MODES,
    DEVICE
}

data class MainUiState(
    val settings: AppSettings = AppSettings(),
    val snapshot: DeviceSnapshot = DeviceSnapshot(),
    val selectedSim: SimSlotInfo? = null,
    val modes: List<NetworkModeOption> = emptyList(),
    val oemProfile: OemCompatibilityProfile = DeviceCompatibilityEngine.evaluate(),
    val voLteSafety: VoLteSafetyStatus? = null,
    val lastOutcome: LaunchOutcome? = null,
    val pendingVoLteConfirmMode: NetworkModeId? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as AutoForceApp
    private val settingsStore = app.settingsStore
    private val monitor = app.telephonyMonitor

    private val _uiState = MutableStateFlow(buildState(settingsStore.settings.value, null, null))
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun refresh() {
        _uiState.update { current ->
            buildState(
                settings = settingsStore.settings.value,
                lastOutcome = current.lastOutcome,
                pendingMode = current.pendingVoLteConfirmMode
            )
        }
    }

    fun selectSimSlot(slotIndex: Int) {
        val currentSims = _uiState.value.snapshot.sims
        if (currentSims.isNotEmpty() && currentSims.none { it.slotIndex == slotIndex }) return
        settingsStore.update { it.copy(selectedSimSlotIndex = slotIndex) }
        refresh()
    }

    fun onModeActionClicked(context: Context, modeId: NetworkModeId) {
        val state = _uiState.value
        val needsWarning = modeId.requiresVoLteForCalls &&
            state.settings.showVoLteWarningBeforeLteOnly &&
            (state.voLteSafety?.isCallRiskyOnLteOnly ?: true)

        if (needsWarning) {
            _uiState.update { it.copy(pendingVoLteConfirmMode = modeId) }
        } else {
            executeOpenMode(context, modeId, preferDirectRadioInfo = true)
        }
    }

    fun confirmPendingVoLteLaunch(context: Context) {
        val pending = _uiState.value.pendingVoLteConfirmMode ?: return
        _uiState.update { it.copy(pendingVoLteConfirmMode = null) }
        executeOpenMode(context, pending, preferDirectRadioInfo = true)
    }

    fun pickSafeModeInstead(context: Context) {
        val safeMode = _uiState.value.voLteSafety?.recommendedModeId
            ?.takeUnless { it == NetworkModeId.LTE_ONLY }
            ?: NetworkModeId.LTE_GSM_WCDMA
        _uiState.update { it.copy(pendingVoLteConfirmMode = null) }
        executeOpenMode(context, safeMode, preferDirectRadioInfo = true)
    }

    fun openRecommendedSafeMode(context: Context) {
        val safeMode = _uiState.value.voLteSafety?.recommendedModeId ?: NetworkModeId.LTE_GSM_WCDMA
        executeOpenMode(context, safeMode, preferDirectRadioInfo = true)
    }

    fun dismissVoLteWarning() {
        _uiState.update { it.copy(pendingVoLteConfirmMode = null) }
    }

    fun openMobileNetworkSettingsOnly(context: Context) {
        executeOpenMode(context, NetworkModeId.AUTOMATIC, preferDirectRadioInfo = false)
    }

    fun openSimAndVoLteSettings(context: Context) {
        _uiState.update { it.copy(pendingVoLteConfirmMode = null) }
        val sim = _uiState.value.selectedSim
        SystemSettingsLauncher.openSimAndVoLteSettings(context, sim)
    }

    fun openPhoneInfoDirect(context: Context) {
        executeOpenMode(context, NetworkModeId.LTE_ONLY, preferDirectRadioInfo = true)
    }

    private fun executeOpenMode(
        context: Context,
        modeId: NetworkModeId,
        preferDirectRadioInfo: Boolean
    ) {
        val state = _uiState.value
        val outcome = SystemSettingsLauncher.openForNetworkMode(
            context = context,
            modeId = modeId,
            selectedSim = state.selectedSim,
            oemProfile = state.oemProfile,
            preferDirectRadioInfo = preferDirectRadioInfo
        )
        _uiState.update { it.copy(lastOutcome = outcome) }
    }

    fun setLanguage(language: AppLanguage) {
        settingsStore.update { it.copy(language = language) }
        refresh()
    }

    fun setThemePreference(theme: ThemePreference) {
        settingsStore.update { it.copy(themePreference = theme) }
        refresh()
    }

    fun setShowVoLteWarning(enabled: Boolean) {
        settingsStore.update { it.copy(showVoLteWarningBeforeLteOnly = enabled) }
        refresh()
    }

    private fun buildState(
        settings: AppSettings,
        lastOutcome: LaunchOutcome?,
        pendingMode: NetworkModeId?
    ): MainUiState {
        val snapshot = monitor.readSnapshot()
        val selectedSim = when {
            snapshot.sims.isEmpty() -> null
            snapshot.sims.size == 1 -> snapshot.sims.first()
            else -> snapshot.sims.firstOrNull { it.slotIndex == settings.selectedSimSlotIndex }
                ?: snapshot.sims.firstOrNull { it.isDefaultData }
                ?: snapshot.sims.first()
        }
        val modes = NetworkModesEngine.buildModes(snapshot)
        val oem = DeviceCompatibilityEngine.evaluate(
            manufacturer = snapshot.manufacturer,
            brand = snapshot.brand,
            model = snapshot.model,
            androidRelease = snapshot.androidRelease,
            sdkInt = snapshot.sdkInt,
            radioInfoAvailableNow = snapshot.radioInfoResolvable
        )
        val voLte = VoiceCallProtectionEngine.assess(snapshot, selectedSim)

        return MainUiState(
            settings = settings.copy(
                selectedSimSlotIndex = selectedSim?.slotIndex ?: settings.selectedSimSlotIndex
            ),
            snapshot = snapshot,
            selectedSim = selectedSim,
            modes = modes,
            oemProfile = oem,
            voLteSafety = voLte,
            lastOutcome = lastOutcome,
            pendingVoLteConfirmMode = pendingMode
        )
    }
}
