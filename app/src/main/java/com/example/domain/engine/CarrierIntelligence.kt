package com.example.domain.engine

import com.example.domain.model.CarrierProfile

object CarrierIntelligence {

    private val knownCarriers = listOf(
        CarrierProfile(
            id = "asiacell",
            nameEn = "Asiacell",
            nameAr = "آسياسيل (Asiacell)",
            mccMncPrefixes = listOf("41805", "418-05"),
            supportsLteCommonly = true,
            voLteNoteEn = "VoLTE depends on line provisioning, device firmware certification, and area IMS coverage. Check official SIM settings and carrier activation; do not assume active without OS IMS verification.",
            voLteNoteAr = "يعتمد VoLTE في آسياسيل على تفعيل الخدمة للخط وتوافق الجهاز وتغطية IMS في منطقتك. يجب التحقق من إعدادات الشريحة وعدم اعتبارها فعالة دون تأكيد النظام.",
            fallbackAdviceEn = "If calls fail to connect while LTE is selected, switch preferred network temporarily to 4G/3G/2G Auto so CSFB voice fallback stays available.",
            fallbackAdviceAr = "إذا تعذرت المكالمات عند اختيار LTE فقط، استخدم وضع 4G/3G/2G التلقائي مؤقتاً للحفاظ على استقبال المكالمات عبر التحويل التلقائي.",
            shortCodeTip = "Check carrier menu / *211# or Asiacell app for VoLTE status."
        ),
        CarrierProfile(
            id = "zain_iq",
            nameEn = "Zain Iraq",
            nameAr = "زين العراق (Zain)",
            mccMncPrefixes = listOf("41820", "41830", "418-20", "418-30"),
            supportsLteCommonly = true,
            voLteNoteEn = "Zain Iraq VoLTE requires SIM/account eligibility and compatible handset IMS profile. This app marks VoLTE active only when Android explicitly confirms IMS registration.",
            voLteNoteAr = "يتطلب VoLTE في زين العراق توافق الجهاز وتفعيل الخدمة من الشركة. لا يعرض التطبيق أن VoLTE فعال إلا عند تأكيد Android لتسجيل IMS فعلياً.",
            fallbackAdviceEn = "Keep Automatic 4G/3G/2G mode enabled if VoLTE is unverified so incoming and outgoing voice calls remain reliable.",
            fallbackAdviceAr = "أبقِ وضع الشبكة التلقائي 4G/3G/2G مفعلاً إذا لم يُؤكَّد VoLTE لضمان استمرار استقبال وإجراء المكالمات.",
            shortCodeTip = "Contact Zain Iraq support or check Zain app for VoLTE eligibility."
        ),
        CarrierProfile(
            id = "korek",
            nameEn = "Korek Telecom",
            nameAr = "كورك تيليكوم (Korek)",
            mccMncPrefixes = listOf("41840", "418-40"),
            supportsLteCommonly = true,
            voLteNoteEn = "Korek LTE voice behavior depends on regional tower support and VoLTE activation per SIM. Always verify IMS status on the device before restricting to LTE-only.",
            voLteNoteAr = "يعتمد دعم المكالمات عبر LTE في كورك على تغطية البرج وتفعيل الخدمة لكل شريحة. تحقق من حالة IMS قبل قصر الشبكة على LTE فقط.",
            fallbackAdviceEn = "Use 4G/3G/2G Auto when VoLTE is not verified to avoid missed calls during active mobile data sessions.",
            fallbackAdviceAr = "استخدم الوضع التلقائي 4G/3G/2G عند عدم تأكيد VoLTE لتجنب فقدان المكالمات أثناء استخدام البيانات.",
            shortCodeTip = "Verify VoLTE activation through Korek customer care."
        )
    )

    val genericCarrier = CarrierProfile(
        id = "generic",
        nameEn = "Mobile Carrier",
        nameAr = "شركة الاتصال",
        mccMncPrefixes = emptyList(),
        supportsLteCommonly = true,
        voLteNoteEn = "VoLTE availability varies by carrier provisioning, SIM age, and Android firmware IMS configuration. Never force LTE-only unless calls are tested and IMS is confirmed.",
        voLteNoteAr = "يتفاوت دعم VoLTE حسب تفعيل شركة الاتصال وحداثة الشريحة وتكوين IMS في النظام. لا تجبر وضع LTE فقط قبل اختبار المكالمات وتأكيد IMS.",
        fallbackAdviceEn = "Keep preferred network on 4G/3G/2G Auto when IMS/VoLTE is inactive or unverified.",
        fallbackAdviceAr = "أبقِ الشبكة على الوضع التلقائي 4G/3G/2G عند عدم تفعيل أو عدم تأكيد VoLTE/IMS.",
        shortCodeTip = "Check your carrier's official app or SIM settings."
    )

    fun resolve(carrierName: String?, mcc: String?, mnc: String?): CarrierProfile {
        val code = if (!mcc.isNullOrBlank() && !mnc.isNullOrBlank()) {
            val paddedMnc = if (mnc.length == 1) "0$mnc" else mnc
            "$mcc$paddedMnc"
        } else {
            ""
        }
        val normalizedName = carrierName.orEmpty().lowercase()

        if (code.isNotEmpty()) {
            knownCarriers.firstOrNull { profile ->
                profile.mccMncPrefixes.any { prefix ->
                    prefix.replace("-", "") == code
                }
            }?.let { return it }
        }

        return when {
            normalizedName.contains("asiacell") || normalizedName.contains("asia cell") ->
                knownCarriers.first { it.id == "asiacell" }
            normalizedName.contains("zain") ->
                knownCarriers.first { it.id == "zain_iq" }
            normalizedName.contains("korek") ->
                knownCarriers.first { it.id == "korek" }
            else -> genericCarrier
        }
    }

    fun supportedIraqiCarriers(): List<CarrierProfile> = knownCarriers
}
