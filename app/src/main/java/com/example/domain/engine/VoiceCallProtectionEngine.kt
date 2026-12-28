package com.example.domain.engine

import com.example.domain.model.DeviceSnapshot
import com.example.domain.model.NetworkModeId
import com.example.domain.model.RadioFamily
import com.example.domain.model.SimSlotInfo
import com.example.domain.model.VerificationStatus
import com.example.domain.model.VoLteSafetyStatus

/**
 * 3-factor VoLTE & Incoming Call Reachability engine.
 *
 * Strictly checks:
 * 1) Phone/device VoLTE & voice hardware capability.
 * 2) SIM card presence & readiness.
 * 3) Carrier VoLTE/IMS registration status.
 *
 * NEVER reports the number as reachable for calls on 4G LTE ONLY unless all three
 * factors are genuinely verified by Android.
 */
object VoiceCallProtectionEngine {

    fun assess(snapshot: DeviceSnapshot, selectedSim: SimSlotInfo?): VoLteSafetyStatus {
        val carrier = CarrierIntelligence.resolve(
            carrierName = selectedSim?.carrierName?.ifBlank { snapshot.carrierName } ?: snapshot.carrierName,
            mcc = selectedSim?.mcc ?: snapshot.mcc,
            mnc = selectedSim?.mnc ?: snapshot.mnc
        )

        // 1. Phone / device VoLTE support
        val deviceVoLteStatus: VerificationStatus = when {
            !snapshot.hasTelephonyHardware || !snapshot.isVoiceCapable -> VerificationStatus.UNSUPPORTED
            snapshot.volTeConfigSupported == true -> VerificationStatus.VERIFIED_ACTIVE
            snapshot.volTeConfigSupported == false -> VerificationStatus.UNSUPPORTED
            !snapshot.hasPhoneStatePermission -> VerificationStatus.PERMISSION_REQUIRED
            snapshot.sdkInt >= 23 -> VerificationStatus.SUPPORTED_UNVERIFIED
            else -> VerificationStatus.UNSUPPORTED
        }

        // 2. SIM card presence & readiness
        val simVoLteStatus: VerificationStatus = when {
            !snapshot.hasTelephonyHardware -> VerificationStatus.UNSUPPORTED
            snapshot.isAirplaneModeOn -> VerificationStatus.VERIFIED_INACTIVE
            snapshot.simReady == false -> VerificationStatus.VERIFIED_INACTIVE
            selectedSim != null && selectedSim.isActive -> {
                when (selectedSim.voLteStatus) {
                    VerificationStatus.VERIFIED_ACTIVE -> VerificationStatus.VERIFIED_ACTIVE
                    VerificationStatus.VERIFIED_INACTIVE -> VerificationStatus.VERIFIED_INACTIVE
                    else -> VerificationStatus.SUPPORTED_UNVERIFIED
                }
            }
            snapshot.simReady == true -> VerificationStatus.SUPPORTED_UNVERIFIED
            !snapshot.hasPhoneStatePermission -> VerificationStatus.PERMISSION_REQUIRED
            else -> VerificationStatus.UNKNOWN
        }

        // 3. Carrier VoLTE / live IMS registration
        val carrierVoLteStatus: VerificationStatus = when {
            snapshot.isAirplaneModeOn -> VerificationStatus.VERIFIED_INACTIVE
            snapshot.imsRegistered == true -> VerificationStatus.VERIFIED_ACTIVE
            snapshot.imsRegistered == false -> VerificationStatus.VERIFIED_INACTIVE
            snapshot.carrierVolTeConfigEnabled == false -> VerificationStatus.UNSUPPORTED
            !snapshot.hasPhoneStatePermission -> VerificationStatus.PERMISSION_REQUIRED
            snapshot.carrierVolTeConfigEnabled == true -> VerificationStatus.SUPPORTED_UNVERIFIED
            else -> VerificationStatus.SYSTEM_RESTRICTED
        }

        // Safe to use LTE ONLY strictly when voice hardware is present AND live IMS/VoLTE is confirmed active
        // AND SIM is not absent/inactive/airplane mode.
        val allThreeVerifiedActive = snapshot.hasTelephonyHardware &&
            snapshot.isVoiceCapable &&
            !snapshot.isAirplaneModeOn &&
            snapshot.simReady != false &&
            snapshot.imsRegistered == true

        val overallVoLteStatus: VerificationStatus = when {
            allThreeVerifiedActive -> VerificationStatus.VERIFIED_ACTIVE
            !snapshot.hasTelephonyHardware || !snapshot.isVoiceCapable -> VerificationStatus.UNSUPPORTED
            snapshot.isAirplaneModeOn || snapshot.simReady == false -> VerificationStatus.VERIFIED_INACTIVE
            snapshot.imsRegistered == false -> VerificationStatus.VERIFIED_INACTIVE
            snapshot.volTeConfigSupported == false || snapshot.carrierVolTeConfigEnabled == false -> VerificationStatus.UNSUPPORTED
            !snapshot.hasPhoneStatePermission -> VerificationStatus.PERMISSION_REQUIRED
            snapshot.volTeConfigSupported == true || snapshot.carrierVolTeConfigEnabled == true -> VerificationStatus.SUPPORTED_UNVERIFIED
            else -> VerificationStatus.SYSTEM_RESTRICTED
        }

        // Incoming calls reachability status:
        // NEVER falsely report VERIFIED_ACTIVE when phone/SIM/carrier VoLTE is unverified or inactive.
        val incomingCallsReachableStatus: VerificationStatus = when {
            !snapshot.hasTelephonyHardware || !snapshot.isVoiceCapable -> VerificationStatus.UNSUPPORTED
            snapshot.isAirplaneModeOn || snapshot.simReady == false -> VerificationStatus.VERIFIED_INACTIVE
            allThreeVerifiedActive -> VerificationStatus.VERIFIED_ACTIVE
            snapshot.imsRegistered == false -> VerificationStatus.VERIFIED_INACTIVE
            snapshot.volTeConfigSupported == false || snapshot.carrierVolTeConfigEnabled == false -> VerificationStatus.UNSUPPORTED
            !snapshot.hasPhoneStatePermission -> VerificationStatus.PERMISSION_REQUIRED
            else -> VerificationStatus.SYSTEM_RESTRICTED
        }

        // Pick best compatible call-safe network mode supported by this hardware
        val recommendedModeId = selectRecommendedMode(snapshot, allThreeVerifiedActive)

        val (expEn, expAr) = when {
            !snapshot.hasTelephonyHardware || !snapshot.isVoiceCapable -> Pair(
                "This device does not support cellular voice calls. Number reachability cannot be enabled here.",
                "هذا الجهاز لا يدعم المكالمات الخلوية الصوتية، لذا لا يمكن تأكيد استقبال المكالمات عليه."
            )
            snapshot.isAirplaneModeOn -> Pair(
                "Airplane Mode is ON. Incoming calls are NOT reachable until Airplane Mode is turned off.",
                "وضع الطيران مفعّل حالياً. لن يستقبل الرقم أي مكالمات حتى يتم إيقاف وضع الطيران."
            )
            snapshot.simReady == false -> Pair(
                "No ready SIM card detected. Incoming calls cannot be confirmed reachable.",
                "لم يتم رصد شريحة اتصال جاهزة. لا يمكن تأكيد توفر الرقم للمكالمات."
            )
            allThreeVerifiedActive -> Pair(
                "Phone, SIM, and carrier IMS/VoLTE are confirmed active. Incoming calls work over 4G LTE while keeping 4G internet connected.",
                "تم تأكيد دعم الجهاز والشريحة وتسجيل IMS/VoLTE من الشركة. يمكنك استقبال المكالمات عبر 4G LTE مع استمرار إنترنت 4G."
            )
            snapshot.imsRegistered == false -> Pair(
                "VoLTE/IMS is NOT registered on this SIM. Do NOT force LTE ONLY — use ${recommendedModeId.systemMenuLabel} so incoming calls stay reachable.",
                "خدمة VoLTE/IMS غير مسجّلة على هذه الشريحة. لا تفرض LTE ONLY واستخدم وضع ${recommendedModeId.systemMenuLabel} للحفاظ على استقبال المكالمات."
            )
            snapshot.volTeConfigSupported == false || snapshot.carrierVolTeConfigEnabled == false -> Pair(
                "Phone or carrier reports VoLTE unavailable. Incoming calls are NOT supported on LTE ONLY; switch to ${recommendedModeId.systemMenuLabel}.",
                "الجهاز أو شركة الاتصال لا تؤكد توفر VoLTE. المكالمات غير مدعومة على LTE ONLY؛ استخدم وضع ${recommendedModeId.systemMenuLabel}."
            )
            !snapshot.hasPhoneStatePermission -> Pair(
                "Grant read-only Phone State permission to verify SIM and VoLTE status. Until verified, the app will NOT claim your number is reachable on 4G LTE ONLY.",
                "امنح صلاحية حالة الهاتف (قراءة فقط) للتحقق من الشريحة وVoLTE. لن يُظهر التطبيق أن الرقم متاح على LTE ONLY قبل التحقق الفعلي."
            )
            else -> Pair(
                "Android restricts verifying live IMS registration on this build, so LTE-only call reachability is NOT confirmed. Use ${recommendedModeId.systemMenuLabel} to protect incoming calls.",
                "يقيّد النظام قراءة حالة تسجيل IMS الفعلية، لذلك لا يمكن تأكيد استقبال المكالمات على LTE ONLY. استخدم الوضع المتوافق ${recommendedModeId.systemMenuLabel} لحماية المكالمات."
            )
        }

        val (dataCallEn, dataCallAr) = when {
            allThreeVerifiedActive -> Pair(
                "4G internet stays active during incoming calls via VoLTE.",
                "يستمر اتصال إنترنت 4G أثناء استقبال المكالمات بفضل VoLTE."
            )
            !snapshot.hasTelephonyHardware || !snapshot.isVoiceCapable -> Pair(
                "Cellular voice is unsupported on this device.",
                "المكالمات الخلوية غير مدعومة على هذا الجهاز."
            )
            else -> Pair(
                "Without verified VoLTE, using ${recommendedModeId.systemMenuLabel} keeps incoming calls reachable; data usually switches to 3G during a call (where supported) and returns to 4G afterward.",
                "عند عدم تأكيد VoLTE، يضمن وضع ${recommendedModeId.systemMenuLabel} استقبال المكالمات مع بقاء البيانات على 3G أثناء المكالمة (عند دعم الشبكة) ثم عودتها إلى 4G فور انتهائها."
            )
        }

        return VoLteSafetyStatus(
            status = overallVoLteStatus,
            deviceVoLteStatus = deviceVoLteStatus,
            simVoLteStatus = simVoLteStatus,
            carrierVoLteStatus = carrierVoLteStatus,
            incomingCallsReachableStatus = incomingCallsReachableStatus,
            canSafelyUseLteOnly = allThreeVerifiedActive,
            recommendedModeId = recommendedModeId,
            imsRegistered = snapshot.imsRegistered,
            isCallRiskyOnLteOnly = !allThreeVerifiedActive,
            carrierNameEn = carrier.nameEn,
            carrierNameAr = carrier.nameAr,
            explanationEn = expEn,
            explanationAr = expAr,
            dataDuringCallEn = dataCallEn,
            dataDuringCallAr = dataCallAr,
            recommendationEn = if (allThreeVerifiedActive) carrier.voLteNoteEn else carrier.fallbackAdviceEn,
            recommendationAr = if (allThreeVerifiedActive) carrier.voLteNoteAr else carrier.fallbackAdviceAr
        )
    }

    private fun selectRecommendedMode(
        snapshot: DeviceSnapshot,
        canSafelyUseLteOnly: Boolean
    ): NetworkModeId {
        if (canSafelyUseLteOnly) return NetworkModeId.LTE_ONLY
        val supported = NetworkModesEngine.supportedOnly(snapshot).map { it.id }.toSet()
        return when {
            NetworkModeId.LTE_GSM_WCDMA in supported -> NetworkModeId.LTE_GSM_WCDMA
            NetworkModeId.LTE_WCDMA in supported -> NetworkModeId.LTE_WCDMA
            snapshot.phoneRadioFamily == RadioFamily.CDMA && NetworkModeId.LTE_CDMA in supported -> NetworkModeId.LTE_CDMA
            else -> NetworkModeId.AUTOMATIC
        }
    }
}
