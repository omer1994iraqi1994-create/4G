package com.example.domain.engine

import com.example.domain.model.DeviceSnapshot
import com.example.domain.model.NetworkModeId
import com.example.domain.model.NetworkModeOption
import com.example.domain.model.RadioFamily

/**
 * Determines which preferred network modes are genuinely applicable on the current device.
 * Unsupported modes are NEVER marked applicable.
 */
object NetworkModesEngine {

    fun buildModes(snapshot: DeviceSnapshot): List<NetworkModeOption> {
        val hasRadio = snapshot.hasTelephonyHardware
        val supportsGsmFamily = hasRadio && snapshot.phoneRadioFamily != RadioFamily.CDMA
        val supportsCdmaFamily = hasRadio && (
            snapshot.supportsCdma ||
                snapshot.phoneRadioFamily == RadioFamily.CDMA ||
                snapshot.phoneRadioFamily == RadioFamily.BOTH
            )

        return listOf(
            NetworkModeOption(
                id = NetworkModeId.LTE_ONLY,
                titleEn = "LTE ONLY",
                titleAr = "LTE ONLY (4G فقط)",
                subtitleEn = "Locks cellular radio to 4G LTE only. Requires VoLTE for voice calls.",
                subtitleAr = "قصر الاتصال على 4G LTE فقط. يتطلب تفعيل VoLTE لاستمرار المكالمات.",
                systemDropdownHint = "LTE only",
                isSupportedOnDevice = hasRadio,
                unsupportedReasonEn = if (!hasRadio) "This device has no cellular modem hardware." else null,
                unsupportedReasonAr = if (!hasRadio) "هذا الجهاز لا يحتوي على مودم اتصال خلوي." else null,
                requiresVoLteForCalls = true
            ),
            NetworkModeOption(
                id = NetworkModeId.LTE_WCDMA,
                titleEn = "LTE/WCDMA",
                titleAr = "LTE/WCDMA (4G / 3G)",
                subtitleEn = "Prioritizes 4G LTE with 3G fallback so voice calls work reliably without VoLTE.",
                subtitleAr = "يفضّل 4G LTE مع دعم 3G لضمان المكالمات حتى عند عدم توفر VoLTE.",
                systemDropdownHint = "LTE/WCDMA",
                isSupportedOnDevice = hasRadio && (supportsGsmFamily || snapshot.phoneRadioFamily == RadioFamily.UNKNOWN),
                unsupportedReasonEn = if (!hasRadio) "No cellular hardware." else if (!supportsGsmFamily) "Requires GSM/WCDMA radio support." else null,
                unsupportedReasonAr = if (!hasRadio) "لا يوجد مودم خلوي." else if (!supportsGsmFamily) "يتطلب دعم شبكات GSM/WCDMA." else null,
                requiresVoLteForCalls = false
            ),
            NetworkModeOption(
                id = NetworkModeId.LTE_GSM,
                titleEn = "LTE/GSM",
                titleAr = "LTE/GSM (4G / 2G)",
                subtitleEn = "Combines 4G LTE data with basic GSM voice fallback where 2G is active.",
                subtitleAr = "يجمع بين 4G LTE والرجوع إلى GSM للمكالمات في المناطق الداعمة لـ 2G.",
                systemDropdownHint = "LTE/GSM (PRL)",
                isSupportedOnDevice = hasRadio && (supportsGsmFamily || snapshot.phoneRadioFamily == RadioFamily.UNKNOWN),
                unsupportedReasonEn = if (!hasRadio) "No cellular hardware." else if (!supportsGsmFamily) "Requires GSM radio support." else null,
                unsupportedReasonAr = if (!hasRadio) "لا يوجد مودم خلوي." else if (!supportsGsmFamily) "يتطلب دعم شبكات GSM." else null,
                requiresVoLteForCalls = false
            ),
            NetworkModeOption(
                id = NetworkModeId.LTE_GSM_WCDMA,
                titleEn = "LTE/GSM/WCDMA",
                titleAr = "LTE/GSM/WCDMA (4G / 3G / 2G)",
                subtitleEn = "Balanced international mode for strong LTE preference and universal call support.",
                subtitleAr = "الوضع المتوازن الأكثر توافقاً لأولوية 4G LTE مع ضمان كامل للمكالمات.",
                systemDropdownHint = "LTE/GSM/WCDMA",
                isSupportedOnDevice = hasRadio && (supportsGsmFamily || snapshot.phoneRadioFamily == RadioFamily.UNKNOWN),
                unsupportedReasonEn = if (!hasRadio) "No cellular hardware." else if (!supportsGsmFamily) "Requires GSM/WCDMA radio support." else null,
                unsupportedReasonAr = if (!hasRadio) "لا يوجد مودم خلوي." else if (!supportsGsmFamily) "يتطلب دعم شبكات GSM/WCDMA." else null,
                requiresVoLteForCalls = false
            ),
            NetworkModeOption(
                id = NetworkModeId.LTE_CDMA,
                titleEn = "LTE/CDMA",
                titleAr = "LTE/CDMA",
                subtitleEn = "For CDMA-capable carriers only. Hidden automatically on GSM-only phones.",
                subtitleAr = "مخصص فقط للأجهزة والشبكات الداعمة لـ CDMA. يُستبعد تلقائياً في أجهزة GSM فقط.",
                systemDropdownHint = "LTE/CDMA (PRL)",
                isSupportedOnDevice = supportsCdmaFamily,
                unsupportedReasonEn = if (!supportsCdmaFamily) {
                    "Not supported: this device reports GSM-only radio (no CDMA hardware/carrier profile)."
                } else null,
                unsupportedReasonAr = if (!supportsCdmaFamily) {
                    "غير مدعوم: هذا الجهاز يعمل بنظام GSM فقط ولا يدعم CDMA."
                } else null,
                requiresVoLteForCalls = false
            ),
            NetworkModeOption(
                id = NetworkModeId.AUTOMATIC,
                titleEn = "Automatic Network Mode",
                titleAr = "الوضع التلقائي (Automatic)",
                subtitleEn = "Recommended safe default managed by Android for optimal call and data balance.",
                subtitleAr = "الخيار الآمن الموصى به لإدارة التوازن بين المكالمات والبيانات تلقائياً.",
                systemDropdownHint = "4G/3G/2G Auto / Global",
                isSupportedOnDevice = hasRadio,
                unsupportedReasonEn = if (!hasRadio) "No cellular hardware." else null,
                unsupportedReasonAr = if (!hasRadio) "لا يوجد مودم خلوي." else null,
                requiresVoLteForCalls = false
            )
        )
    }

    fun supportedOnly(snapshot: DeviceSnapshot): List<NetworkModeOption> =
        buildModes(snapshot).filter { it.isSupportedOnDevice }
}
