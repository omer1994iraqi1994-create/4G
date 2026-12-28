package com.example.domain.engine

import android.os.Build
import com.example.domain.model.OemCompatibilityProfile
import com.example.domain.model.OemSettingsComponent

/**
 * Smart OEM compatibility engine covering:
 * Samsung, Xiaomi, Redmi, POCO, OPPO, Realme, Vivo, Motorola, Nokia, OnePlus + Generic Android.
 */
object DeviceCompatibilityEngine {

    private data class OemSpec(
        val key: String,
        val displayName: String,
        val radioInfoOftenRestricted: Boolean,
        val preferredComponents: List<OemSettingsComponent>,
        val pathSummaryEn: String,
        val pathSummaryAr: String,
        val stepsEn: String,
        val stepsAr: String,
        val restrictionNoteEn: String,
        val restrictionNoteAr: String
    )

    private val oemSpecs = listOf(
        OemSpec(
            key = "samsung",
            displayName = "Samsung",
            radioInfoOftenRestricted = true,
            preferredComponents = listOf(
                OemSettingsComponent("com.samsung.android.app.telephonyui", "com.samsung.android.app.telephonyui.netsettings.ui.NetSettingsActivity"),
                OemSettingsComponent("com.android.settings", "com.android.settings.Settings\$MobileNetworkSettingsActivity")
            ),
            pathSummaryEn = "Settings > Connections > Mobile networks > Network mode",
            pathSummaryAr = "الضبط > الاتصالات > شبكات الهواتف المحمولة > نمط الشبكة",
            stepsEn = "Select your target SIM, then tap Network mode. If RadioInfo is blocked by One UI, choose the highest LTE option available there.",
            stepsAr = "اختر الشريحة المطلوبة ثم اضغط نمط الشبكة. إذا حجبت واجهة One UI شاشة معلومات الهاتف، اختر أعلى خيار LTE متاح هناك.",
            restrictionNoteEn = "Samsung One UI restricts silent network switching and hides RadioInfo on most recent Android builds.",
            restrictionNoteAr = "تقيّد واجهة One UI في سامسونج تغيير الشبكة بصمت وغالباً تخفي شاشة معلومات الهاتف في الإصدارات الحديثة."
        ),
        OemSpec(
            key = "xiaomi",
            displayName = "Xiaomi",
            radioInfoOftenRestricted = false,
            preferredComponents = listOf(
                OemSettingsComponent("com.android.phone", "com.android.phone.settings.MobileNetworkSettings"),
                OemSettingsComponent("com.android.settings", "com.android.settings.Settings\$SimSettingsActivity")
            ),
            pathSummaryEn = "Phone Information (RadioInfo) or Settings > Mobile networks > SIM > Preferred network type",
            pathSummaryAr = "معلومات الهاتف (RadioInfo) أو الإعدادات > شبكة الجوال > الشريحة > نوع الشبكة المفضل",
            stepsEn = "In Phone Information, pick the correct Phone index (Phone 0 = SIM 1, Phone 1 = SIM 2) and select 'LTE only' from Set Preferred Network Type.",
            stepsAr = "في شاشة معلومات الهاتف اختر رقم الشريحة الصحيح (Phone 0 = SIM 1، Phone 1 = SIM 2) ثم اختر «LTE only» من نوع الشبكة المفضل.",
            restrictionNoteEn = "Xiaomi HyperOS/MIUI commonly supports opening Phone Information directly, though silent switching remains blocked without system privileges.",
            restrictionNoteAr = "غالباً تدعم أجهزة Xiaomi فتح شاشة معلومات الهاتف مباشرة، لكن التغيير الصامت غير مسموح دون صلاحيات النظام."
        ),
        OemSpec(
            key = "redmi",
            displayName = "Redmi",
            radioInfoOftenRestricted = false,
            preferredComponents = listOf(
                OemSettingsComponent("com.android.phone", "com.android.phone.settings.MobileNetworkSettings"),
                OemSettingsComponent("com.android.settings", "com.android.settings.Settings\$SimSettingsActivity")
            ),
            pathSummaryEn = "Phone Information (RadioInfo) or Settings > SIM cards & mobile networks",
            pathSummaryAr = "معلومات الهاتف (RadioInfo) أو الإعدادات > بطاقات SIM وشبكات الجوال",
            stepsEn = "Choose Phone 0 (SIM 1) or Phone 1 (SIM 2), then pick LTE only. Verify VoLTE is enabled first so calls keep working.",
            stepsAr = "اختر Phone 0 للشريحة الأولى أو Phone 1 للشريحة الثانية ثم حدد LTE only. تأكد من تفعيل VoLTE أولاً لحماية المكالمات.",
            restrictionNoteEn = "Some Redmi carrier ROMs may hide the LTE only entry inside standard Mobile Network Settings; Phone Information is tried first.",
            restrictionNoteAr = "بعض إصدارات Redmi تخفي خيار LTE only داخل الإعدادات العادية، لذا يحاول التطبيق فتح معلومات الهاتف أولاً."
        ),
        OemSpec(
            key = "poco",
            displayName = "POCO",
            radioInfoOftenRestricted = false,
            preferredComponents = listOf(
                OemSettingsComponent("com.android.phone", "com.android.phone.settings.MobileNetworkSettings"),
                OemSettingsComponent("com.android.settings", "com.android.settings.Settings\$SimSettingsActivity")
            ),
            pathSummaryEn = "Phone Information (RadioInfo) or Settings > Mobile networks",
            pathSummaryAr = "معلومات الهاتف (RadioInfo) أو الإعدادات > شبكات الجوال",
            stepsEn = "Select Phone 0 (SIM 1) or Phone 1 (SIM 2) carefully before changing Set Preferred Network Type.",
            stepsAr = "تأكد من اختيار Phone 0 (SIM 1) أو Phone 1 (SIM 2) بدقة قبل تغيير نوع الشبكة المفضل.",
            restrictionNoteEn = "POCO HyperOS/MIUI allows viewing Phone Information on most models; changes must be picked manually by the user.",
            restrictionNoteAr = "تدعم معظم أجهزة POCO فتح معلومات الهاتف، ويجب على المستخدم اختيار النمط يدوياً داخل النظام."
        ),
        OemSpec(
            key = "oppo",
            displayName = "OPPO",
            radioInfoOftenRestricted = true,
            preferredComponents = listOf(
                OemSettingsComponent("com.oplus.wirelesssettings", "com.oplus.wirelesssettings.WirelessSettingsActivity"),
                OemSettingsComponent("com.android.settings", "com.android.settings.Settings\$MobileNetworkSettingsActivity")
            ),
            pathSummaryEn = "Settings > Mobile network > Select SIM > Preferred network type",
            pathSummaryAr = "الإعدادات > شبكة الجوال > اختر الشريحة > نوع الشبكة المفضل",
            stepsEn = "If ColorOS blocks Phone Information, open your target SIM inside Mobile Network settings and select Preferred network type.",
            stepsAr = "إذا حجبت واجهة ColorOS شاشة معلومات الهاتف، افتح الشريحة المطلوبة داخل شبكة الجوال واختر نوع الشبكة المفضل.",
            restrictionNoteEn = "ColorOS frequently restricts RadioInfo shortcuts on Android 12+ builds, so this app falls back safely to Mobile Network settings.",
            restrictionNoteAr = "تقوم ColorOS غالباً بتقييد اختصار معلومات الهاتف في أندرويد 12+، لذا ينتقل التطبيق تلقائياً لإعدادات شبكة الجوال."
        ),
        OemSpec(
            key = "realme",
            displayName = "Realme",
            radioInfoOftenRestricted = true,
            preferredComponents = listOf(
                OemSettingsComponent("com.oplus.wirelesssettings", "com.oplus.wirelesssettings.WirelessSettingsActivity"),
                OemSettingsComponent("com.android.settings", "com.android.settings.Settings\$MobileNetworkSettingsActivity")
            ),
            pathSummaryEn = "Settings > Mobile network > SIM slot > Preferred network type",
            pathSummaryAr = "الإعدادات > شبكة الجوال > الشريحة > نوع الشبكة المفضل",
            stepsEn = "Tap the SIM you selected in this app and choose LTE/4G mode (or LTE only if RadioInfo opens directly on your build).",
            stepsAr = "اضغط على الشريحة المحددة واختر وضع 4G/LTE (أو LTE only إذا فتحت شاشة معلومات الهاتف على جهازك).",
            restrictionNoteEn = "Realme UI shares ColorOS security rules that block silent non-system preferred network switching.",
            restrictionNoteAr = "تتبع Realme UI قيود ColorOS التي تمنع تغيير نمط الشبكة بصمت للتطبيقات غير التابعة للنظام."
        ),
        OemSpec(
            key = "vivo",
            displayName = "Vivo",
            radioInfoOftenRestricted = true,
            preferredComponents = listOf(
                OemSettingsComponent("com.vivo.settings", "com.vivo.settings.MobileNetworkSettings"),
                OemSettingsComponent("com.android.settings", "com.android.settings.Settings\$MobileNetworkSettingsActivity")
            ),
            pathSummaryEn = "Settings > Network & internet > SIM card & mobile network > Preferred network type",
            pathSummaryAr = "الإعدادات > الشبكة والإنترنت > بطاقة SIM وشبكة الجوال > نوع الشبكة المفضل",
            stepsEn = "Pick your target SIM slot and adjust Preferred network type. On unlocked Funtouch OS builds, Phone Information may open directly.",
            stepsAr = "اختر الشريحة المطلوبة واضبط نوع الشبكة المفضل. قد تفتح شاشة معلومات الهاتف مباشرة على بعض إصدارات Funtouch OS.",
            restrictionNoteEn = "Vivo Funtouch OS/OriginOS may block direct RadioInfo access depending on region and security patch.",
            restrictionNoteAr = "قد تمنع واجهة Funtouch OS/OriginOS الوصول المباشر لشاشة معلومات الهاتف حسب المنطقة والتحديث الأمني."
        ),
        OemSpec(
            key = "motorola",
            displayName = "Motorola",
            radioInfoOftenRestricted = false,
            preferredComponents = listOf(
                OemSettingsComponent("com.android.settings", "com.android.settings.Settings\$MobileNetworkSettingsActivity")
            ),
            pathSummaryEn = "Phone Information (RadioInfo) or Settings > Network & internet > Mobile network > Preferred network type",
            pathSummaryAr = "معلومات الهاتف (RadioInfo) أو الإعدادات > الشبكة والإنترنت > شبكة الجوال > نوع الشبكة المفضل",
            stepsEn = "Pick Phone 0 (SIM 1) or Phone 1 (SIM 2) in Phone Information, or choose Preferred network type inside Mobile network settings.",
            stepsAr = "اختر Phone 0 (SIM 1) أو Phone 1 (SIM 2) في معلومات الهاتف أو اضبط نوع الشبكة المفضل داخل شبكة الجوال.",
            restrictionNoteEn = "Near-stock Motorola Android generally supports standard system shortcuts smoothly without root.",
            restrictionNoteAr = "تدعم هواتف Motorola القريبة من أندرويد الخام اختصارات النظام القياسية بسلاسة دون روت."
        ),
        OemSpec(
            key = "nokia",
            displayName = "Nokia",
            radioInfoOftenRestricted = false,
            preferredComponents = listOf(
                OemSettingsComponent("com.android.settings", "com.android.settings.Settings\$MobileNetworkSettingsActivity")
            ),
            pathSummaryEn = "Phone Information (RadioInfo) or Settings > Network & internet > SIMs > Preferred network type",
            pathSummaryAr = "معلومات الهاتف (RadioInfo) أو الإعدادات > الشبكة والإنترنت > الشرائح > نوع الشبكة المفضل",
            stepsEn = "Confirm the active Phone index matches your selected SIM, then pick LTE only or LTE/WCDMA.",
            stepsAr = "تحقق من تطابق رقم الشريحة ثم اختر LTE only أو LTE/WCDMA حسب دعم المكالمات لديك.",
            restrictionNoteEn = "Nokia Android One / stock builds typically expose standard Mobile Network settings cleanly.",
            restrictionNoteAr = "تعرض هواتف Nokia بنظام أندرويد الخام إعدادات شبكة الجوال القياسية بوضوح."
        ),
        OemSpec(
            key = "oneplus",
            displayName = "OnePlus",
            radioInfoOftenRestricted = true,
            preferredComponents = listOf(
                OemSettingsComponent("com.oplus.wirelesssettings", "com.oplus.wirelesssettings.WirelessSettingsActivity"),
                OemSettingsComponent("com.android.settings", "com.android.settings.Settings\$MobileNetworkSettingsActivity")
            ),
            pathSummaryEn = "Settings > Mobile network > Select SIM > Preferred network type",
            pathSummaryAr = "الإعدادات > شبكة الجوال > اختر الشريحة > نوع الشبكة المفضل",
            stepsEn = "On OxygenOS, select your target SIM and choose Preferred network type. If RadioInfo is permitted on your build, it opens first.",
            stepsAr = "في واجهة OxygenOS اختر الشريحة المطلوبة ثم نوع الشبكة المفضل. وإذا سمح الجهاز بمعلومات الهاتف فستفتح أولاً.",
            restrictionNoteEn = "Newer OxygenOS builds (Android 13+) follow ColorOS restrictions on hidden RadioInfo shortcuts.",
            restrictionNoteAr = "الإصدارات الحديثة من OxygenOS (أندرويد 13+) تطبق قيوداً على اختصارات معلومات الهاتف المخفية."
        )
    )

    private val genericSpec = OemSpec(
        key = "generic",
        displayName = "Android",
        radioInfoOftenRestricted = true,
        preferredComponents = listOf(
            OemSettingsComponent("com.android.settings", "com.android.settings.Settings\$MobileNetworkSettingsActivity")
        ),
        pathSummaryEn = "Phone Information (if available) or Settings > Mobile network > Preferred network type",
        pathSummaryAr = "معلومات الهاتف (إن توفر) أو الإعدادات > شبكة الجوال > نوع الشبكة المفضل",
        stepsEn = "Select your target SIM carefully, then choose your desired network mode inside Android system settings.",
        stepsAr = "اختر الشريحة المطلوبة بعناية ثم حدد نمط الشبكة المناسب داخل إعدادات النظام.",
        restrictionNoteEn = "Standard Android prohibits third-party apps from changing preferred radio mode silently without system/carrier privileges.",
        restrictionNoteAr = "يمنع نظام أندرويد التطبيقات العادية من تغيير نمط الشبكة بصمت دون صلاحيات النظام أو شركة الاتصالات."
    )

    fun evaluate(
        manufacturer: String = Build.MANUFACTURER.orEmpty(),
        brand: String = Build.BRAND.orEmpty(),
        model: String = Build.MODEL.orEmpty(),
        androidRelease: String = Build.VERSION.RELEASE.orEmpty(),
        sdkInt: Int = Build.VERSION.SDK_INT,
        radioInfoAvailableNow: Boolean = false
    ): OemCompatibilityProfile {
        val search = "$manufacturer $brand $model".lowercase()
        val matched = oemSpecs.firstOrNull { search.contains(it.key) } ?: genericSpec

        val displayBrand = if (matched.key == "generic" && manufacturer.isNotBlank()) {
            manufacturer.replaceFirstChar { it.uppercase() }
        } else {
            matched.displayName
        }

        return OemCompatibilityProfile(
            brandKey = matched.key,
            displayName = displayBrand,
            manufacturerRaw = manufacturer.ifBlank { "Android" },
            model = model.ifBlank { "Device" },
            androidRelease = androidRelease.ifBlank { "API $sdkInt" },
            sdkInt = sdkInt,
            radioInfoOftenRestricted = matched.radioInfoOftenRestricted,
            radioInfoAvailableNow = radioInfoAvailableNow,
            preferredSettingsComponents = matched.preferredComponents,
            pathSummaryEn = matched.pathSummaryEn,
            pathSummaryAr = matched.pathSummaryAr,
            stepsToSelectLteEn = matched.stepsEn,
            stepsToSelectLteAr = matched.stepsAr,
            restrictionNoteEn = matched.restrictionNoteEn,
            restrictionNoteAr = matched.restrictionNoteAr
        )
    }

    fun supportedBrands(): List<String> = oemSpecs.map { it.key }
}
