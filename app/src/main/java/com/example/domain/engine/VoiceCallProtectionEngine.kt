package com.example.domain.engine

import com.example.domain.model.DeviceSnapshot
import com.example.domain.model.SimSlotInfo
import com.example.domain.model.VerificationStatus
import com.example.domain.model.VoLteSafetyStatus

/**
 * Honest VoLTE call-safety evaluator.
 * NEVER reports VoLTE as active unless Android explicitly confirms IMS registration.
 */
object VoiceCallProtectionEngine {

    fun assess(snapshot: DeviceSnapshot, selectedSim: SimSlotInfo?): VoLteSafetyStatus {
        val carrier = CarrierIntelligence.resolve(
            carrierName = selectedSim?.carrierName?.ifBlank { snapshot.carrierName } ?: snapshot.carrierName,
            mcc = selectedSim?.mcc ?: snapshot.mcc,
            mnc = selectedSim?.mnc ?: snapshot.mnc
        )

        val status: VerificationStatus = when {
            snapshot.imsRegistered == true -> VerificationStatus.VERIFIED_ACTIVE
            snapshot.imsRegistered == false && snapshot.volTeConfigSupported == true -> VerificationStatus.VERIFIED_INACTIVE
            snapshot.volTeConfigSupported == false -> VerificationStatus.UNSUPPORTED
            !snapshot.hasPhoneStatePermission -> VerificationStatus.PERMISSION_REQUIRED
            snapshot.volTeConfigSupported == true -> VerificationStatus.SUPPORTED_UNVERIFIED
            else -> VerificationStatus.SYSTEM_RESTRICTED
        }

        // Only safe to lock LTE ONLY when VoLTE/IMS is actually confirmed active
        val riskyOnLteOnly = status != VerificationStatus.VERIFIED_ACTIVE

        val (expEn, expAr) = when (status) {
            VerificationStatus.VERIFIED_ACTIVE -> Pair(
                "Android confirmed IMS/VoLTE registration is active. Incoming and outgoing voice calls should work over 4G LTE.",
                "أكد النظام أن تسجيل IMS/VoLTE فعّال حالياً. يُتوقع عمل المكالمات الواردة والصادرة عبر 4G LTE."
            )
            VerificationStatus.VERIFIED_INACTIVE -> Pair(
                "VoLTE/IMS is currently NOT registered. Locking LTE ONLY can block incoming and outgoing voice calls.",
                "خدمة VoLTE/IMS غير مسجّلة حالياً. قفل الشبكة على LTE ONLY قد يعطّل استقبال وإجراء المكالمات الصوتية."
            )
            VerificationStatus.UNSUPPORTED -> Pair(
                "VoLTE is reported unavailable for this SIM or device. Do NOT force LTE ONLY if you rely on regular voice calls.",
                "تشير إعدادات الشريحة أو الجهاز إلى عدم توفر VoLTE. تجنب وضع LTE ONLY إذا كنت تعتمد على المكالمات العادية."
            )
            VerificationStatus.PERMISSION_REQUIRED -> Pair(
                "Phone State permission is needed to check carrier info and VoLTE flags. Without verification, treat LTE ONLY as risky for calls.",
                "يلزم منح صلاحية حالة الهاتف لقراءة بيانات الشريحة والتحقق من VoLTE. بدون التحقق قد تتعطل المكالمات على LTE ONLY."
            )
            VerificationStatus.SUPPORTED_UNVERIFIED,
            VerificationStatus.SYSTEM_RESTRICTED,
            VerificationStatus.UNKNOWN -> Pair(
                "Android restricts reading live IMS registration on this build, so VoLTE cannot be confirmed active. Verify VoLTE in SIM settings before using LTE ONLY.",
                "يقيّد النظام قراءة حالة تسجيل IMS على هذا الإصدار، لذا لا يمكن تأكيد تفعيل VoLTE. تحقق من خيار VoLTE في إعدادات الشريحة قبل اختيار LTE ONLY."
            )
        }

        return VoLteSafetyStatus(
            status = status,
            imsRegistered = snapshot.imsRegistered,
            isCallRiskyOnLteOnly = riskyOnLteOnly,
            carrierNameEn = carrier.nameEn,
            carrierNameAr = carrier.nameAr,
            explanationEn = expEn,
            explanationAr = expAr,
            recommendationEn = if (riskyOnLteOnly) carrier.fallbackAdviceEn else carrier.voLteNoteEn,
            recommendationAr = if (riskyOnLteOnly) carrier.fallbackAdviceAr else carrier.voLteNoteAr
        )
    }
}
