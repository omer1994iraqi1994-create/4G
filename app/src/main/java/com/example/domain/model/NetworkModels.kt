package com.example.domain.model

enum class AppLanguage(val code: String, val isRtl: Boolean) {
    ARABIC("ar", true),
    ENGLISH("en", false)
}

enum class ThemePreference {
    DARK, LIGHT, SYSTEM
}

enum class RadioFamily {
    GSM,
    CDMA,
    BOTH,
    NONE,
    UNKNOWN
}

enum class VerificationStatus {
    VERIFIED_ACTIVE,
    VERIFIED_INACTIVE,
    SUPPORTED_UNVERIFIED,
    UNSUPPORTED,
    PERMISSION_REQUIRED,
    SYSTEM_RESTRICTED,
    UNKNOWN
}

enum class NetworkModeId(
    val systemMenuLabel: String,
    val requiresVoLteForCalls: Boolean
) {
    LTE_ONLY("LTE only", true),
    LTE_WCDMA("LTE/WCDMA", false),
    LTE_GSM("LTE/GSM", false),
    LTE_GSM_WCDMA("LTE/GSM/WCDMA", false),
    LTE_CDMA("LTE/CDMA", false),
    AUTOMATIC("Automatic (4G/3G/2G Auto)", false)
}

data class NetworkModeOption(
    val id: NetworkModeId,
    val titleEn: String,
    val titleAr: String,
    val subtitleEn: String,
    val subtitleAr: String,
    val systemDropdownHint: String,
    val isSupportedOnDevice: Boolean,
    val unsupportedReasonEn: String? = null,
    val unsupportedReasonAr: String? = null,
    val requiresVoLteForCalls: Boolean
)

data class SimSlotInfo(
    val slotIndex: Int,
    val subscriptionId: Int,
    val displayName: String,
    val carrierName: String,
    val mcc: String?,
    val mnc: String?,
    val isDefaultData: Boolean,
    val isDefaultVoice: Boolean,
    val isActive: Boolean = true,
    val radioFamily: RadioFamily = RadioFamily.UNKNOWN,
    val currentNetworkLabel: String = "",
    val voLteStatus: VerificationStatus = VerificationStatus.UNKNOWN
)

data class CarrierProfile(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val mccMncPrefixes: List<String>,
    val supportsLteCommonly: Boolean,
    val voLteNoteEn: String,
    val voLteNoteAr: String,
    val fallbackAdviceEn: String,
    val fallbackAdviceAr: String,
    val shortCodeTip: String
)

data class VoLteSafetyStatus(
    val status: VerificationStatus,
    val deviceVoLteStatus: VerificationStatus,
    val simVoLteStatus: VerificationStatus,
    val carrierVoLteStatus: VerificationStatus,
    val incomingCallsReachableStatus: VerificationStatus,
    val canSafelyUseLteOnly: Boolean,
    val recommendedModeId: NetworkModeId,
    val imsRegistered: Boolean?,
    val isCallRiskyOnLteOnly: Boolean,
    val carrierNameEn: String,
    val carrierNameAr: String,
    val explanationEn: String,
    val explanationAr: String,
    val dataDuringCallEn: String,
    val dataDuringCallAr: String,
    val recommendationEn: String,
    val recommendationAr: String
)

enum class LaunchOutcomeType {
    OPENED_RADIO_INFO,
    OPENED_OEM_SETTINGS,
    OPENED_MOBILE_SETTINGS,
    OPENED_SIM_SETTINGS,
    OPENED_GENERAL_SETTINGS,
    FAILED_NO_HANDLER
}

data class LaunchOutcome(
    val type: LaunchOutcomeType,
    val targetModeLabel: String,
    val targetSimLabel: String,
    val titleEn: String,
    val titleAr: String,
    val detailEn: String,
    val detailAr: String,
    val timestampMs: Long = System.currentTimeMillis()
)

data class OemSettingsComponent(
    val packageName: String,
    val className: String
)

data class OemCompatibilityProfile(
    val brandKey: String,
    val displayName: String,
    val manufacturerRaw: String,
    val model: String,
    val androidRelease: String,
    val sdkInt: Int,
    val radioInfoOftenRestricted: Boolean,
    val radioInfoAvailableNow: Boolean,
    val preferredSettingsComponents: List<OemSettingsComponent>,
    val pathSummaryEn: String,
    val pathSummaryAr: String,
    val stepsToSelectLteEn: String,
    val stepsToSelectLteAr: String,
    val restrictionNoteEn: String,
    val restrictionNoteAr: String
)

data class DeviceSnapshot(
    val hasTelephonyHardware: Boolean = true,
    val isVoiceCapable: Boolean = true,
    val hasPhoneStatePermission: Boolean = false,
    val simReady: Boolean? = null,
    val sims: List<SimSlotInfo> = emptyList(),
    val defaultDataSubId: Int? = null,
    val defaultVoiceSubId: Int? = null,
    val phoneRadioFamily: RadioFamily = RadioFamily.UNKNOWN,
    val supportsCdma: Boolean = false,
    val isAirplaneModeOn: Boolean = false,
    val carrierName: String = "",
    val mcc: String? = null,
    val mnc: String? = null,
    val imsRegistered: Boolean? = null,
    val volTeConfigSupported: Boolean? = null,
    val carrierVolTeConfigEnabled: Boolean? = null,
    val currentNetworkLabel: String = "",
    val radioInfoResolvable: Boolean = false,
    val manufacturer: String = "",
    val brand: String = "",
    val model: String = "",
    val androidRelease: String = "",
    val sdkInt: Int = 0
)

data class AppSettings(
    val language: AppLanguage = AppLanguage.ARABIC,
    val themePreference: ThemePreference = ThemePreference.DARK,
    val showVoLteWarningBeforeLteOnly: Boolean = true,
    val selectedSimSlotIndex: Int = 0
)
