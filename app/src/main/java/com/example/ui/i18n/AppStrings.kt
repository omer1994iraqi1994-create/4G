package com.example.ui.i18n

import androidx.compose.runtime.Immutable
import com.example.domain.model.AppLanguage
import com.example.domain.model.VerificationStatus

@Immutable
data class AppStrings(
    val isArabic: Boolean,
    val appTitle: String,
    val appSubtitle: String,
    // Navigation (3 clean focused tabs)
    val navHome: String,
    val navModes: String,
    val navDevice: String,
    // Home
    val set4gOnly: String,
    val set4gOnlyHint: String,
    val simSelectorTitle: String,
    val singleSimNote: String,
    val defaultDataBadge: String,
    val defaultVoiceBadge: String,
    val selectedSimReminder: String,
    val quickActionsTitle: String,
    val openPhoneInfoLabel: String,
    val openMobileSettingsLabel: String,
    val openVoLteSettingsLabel: String,
    val refreshLabel: String,
    val voLteStatusTitle: String,
    val currentModeLabel: String,
    val radioInfoAvailableLabel: String,
    val directPathAvailable: String,
    val systemFallbackOnly: String,
    val grantPermission: String,
    val permissionExplainTitle: String,
    val permissionExplainBody: String,
    val lastActionTitle: String,
    val honestyNote: String,
    // Incoming Call Protection (3-Factor VoLTE)
    val callProtectionTitle: String,
    val phoneCheckLabel: String,
    val simCheckLabel: String,
    val carrierCheckLabel: String,
    val incomingCallsLabel: String,
    val recommendedModeLabel: String,
    val openSafeModeButton: String,
    val dataDuringCallLabel: String,
    val recommendedBadge: String,
    // VoLTE Warning Dialog
    val voLteWarningTitle: String,
    val voLteWarningBody: String,
    val continueToSettings: String,
    val chooseSafeMode: String,
    val openSimVoLte: String,
    val cancel: String,
    // Modes Page
    val modesTitle: String,
    val modesSubtitle: String,
    val supportedModesHeader: String,
    val unsupportedModesHeader: String,
    val requiresVoLteBadge: String,
    val callSafeBadge: String,
    val openInSystemButton: String,
    val noHardwareMessage: String,
    // Device / Compatibility / Settings Page
    val deviceTitle: String,
    val oemPathTitle: String,
    val oemStepsTitle: String,
    val oemDirectoryTitle: String,
    val voLteGuideTitle: String,
    val carrierNotesTitle: String,
    val preferencesTitle: String,
    val languageLabel: String,
    val themeLabel: String,
    val themeDark: String,
    val themeLight: String,
    val themeSystem: String,
    val voLteDialogToggle: String,
    val voLteDialogToggleDesc: String,
    val securityTitle: String,
    val securityPoint1: String,
    val securityPoint2: String,
    val securityPoint3: String,
    val securityPoint4: String
) {
    fun voLteStatusText(status: VerificationStatus): String = if (isArabic) {
        when (status) {
            VerificationStatus.VERIFIED_ACTIVE -> "مؤكد • فعّال"
            VerificationStatus.VERIFIED_INACTIVE -> "مؤكد • غير فعّال"
            VerificationStatus.SUPPORTED_UNVERIFIED -> "مدعوم • غير مؤكد"
            VerificationStatus.UNSUPPORTED -> "غير مدعوم"
            VerificationStatus.PERMISSION_REQUIRED -> "يتطلب صلاحية"
            VerificationStatus.SYSTEM_RESTRICTED -> "مقيد من النظام"
            VerificationStatus.UNKNOWN -> "غير محدد"
        }
    } else {
        when (status) {
            VerificationStatus.VERIFIED_ACTIVE -> "Verified • Active"
            VerificationStatus.VERIFIED_INACTIVE -> "Verified • Inactive"
            VerificationStatus.SUPPORTED_UNVERIFIED -> "Supported • Unverified"
            VerificationStatus.UNSUPPORTED -> "Unsupported"
            VerificationStatus.PERMISSION_REQUIRED -> "Permission Needed"
            VerificationStatus.SYSTEM_RESTRICTED -> "System Restricted"
            VerificationStatus.UNKNOWN -> "Unknown"
        }
    }

    fun shortCheckText(status: VerificationStatus): String = if (isArabic) {
        when (status) {
            VerificationStatus.VERIFIED_ACTIVE -> "مؤكد ✓"
            VerificationStatus.VERIFIED_INACTIVE -> "غير فعّال"
            VerificationStatus.SUPPORTED_UNVERIFIED -> "غير مؤكد"
            VerificationStatus.UNSUPPORTED -> "غير مدعوم"
            VerificationStatus.PERMISSION_REQUIRED -> "صلاحية"
            VerificationStatus.SYSTEM_RESTRICTED -> "مقيّد"
            VerificationStatus.UNKNOWN -> "غير محدد"
        }
    } else {
        when (status) {
            VerificationStatus.VERIFIED_ACTIVE -> "Verified"
            VerificationStatus.VERIFIED_INACTIVE -> "Inactive"
            VerificationStatus.SUPPORTED_UNVERIFIED -> "Unverified"
            VerificationStatus.UNSUPPORTED -> "Unsupported"
            VerificationStatus.PERMISSION_REQUIRED -> "Permission"
            VerificationStatus.SYSTEM_RESTRICTED -> "Restricted"
            VerificationStatus.UNKNOWN -> "Unknown"
        }
    }

    fun callReachabilityText(status: VerificationStatus): String = if (isArabic) {
        when (status) {
            VerificationStatus.VERIFIED_ACTIVE -> "متاح على 4G (VoLTE مؤكد)"
            VerificationStatus.VERIFIED_INACTIVE -> "غير متاح على LTE ONLY"
            VerificationStatus.UNSUPPORTED -> "غير مدعوم على هذا الجهاز/الشريحة"
            VerificationStatus.PERMISSION_REQUIRED -> "غير مؤكد — يلزم التحقق"
            VerificationStatus.SUPPORTED_UNVERIFIED,
            VerificationStatus.SYSTEM_RESTRICTED,
            VerificationStatus.UNKNOWN -> "غير مؤكد على LTE ONLY"
        }
    } else {
        when (status) {
            VerificationStatus.VERIFIED_ACTIVE -> "Reachable on 4G (VoLTE Verified)"
            VerificationStatus.VERIFIED_INACTIVE -> "Not Reachable on LTE ONLY"
            VerificationStatus.UNSUPPORTED -> "Unsupported on Device/SIM"
            VerificationStatus.PERMISSION_REQUIRED -> "Unverified — Check Permission"
            VerificationStatus.SUPPORTED_UNVERIFIED,
            VerificationStatus.SYSTEM_RESTRICTED,
            VerificationStatus.UNKNOWN -> "Not Confirmed on LTE ONLY"
        }
    }

    companion object {
        fun forLanguage(language: AppLanguage): AppStrings =
            if (language == AppLanguage.ARABIC) ArabicStrings else EnglishStrings
    }
}

val ArabicStrings = AppStrings(
    isArabic = true,
    appTitle = "4G LTE Only Pro",
    appSubtitle = "وصول سريع وآمن إلى 4G LTE مع حماية استقبال المكالمات",
    navHome = "4G ONLY",
    navModes = "الأوضاع",
    navDevice = "الجهاز",
    set4gOnly = "SET 4G ONLY",
    set4gOnlyHint = "يفحص جاهزية VoLTE قبل توجيهك إلى LTE only لحماية المكالمات",
    simSelectorTitle = "اختيار الشريحة المستهدفة",
    singleSimNote = "جهاز بشريحة واحدة — سيتم توجيهك مباشرة للشريحة النشطة.",
    defaultDataBadge = "البيانات",
    defaultVoiceBadge = "المكالمات",
    selectedSimReminder = "الشريحة المحددة:",
    quickActionsTitle = "اختصارات النظام",
    openPhoneInfoLabel = "معلومات الهاتف",
    openMobileSettingsLabel = "شبكة الجوال",
    openVoLteSettingsLabel = "إعدادات VoLTE",
    refreshLabel = "تحديث",
    voLteStatusTitle = "حالة VoLTE",
    currentModeLabel = "الشبكة الحالية",
    radioInfoAvailableLabel = "مسار الفتح",
    directPathAvailable = "معلومات الهاتف متاحة",
    systemFallbackOnly = "إعدادات النظام البديلة",
    grantPermission = "منح الصلاحية",
    permissionExplainTitle = "إظهار أسماء الشركات والشرائح",
    permissionExplainBody = "امنح صلاحية حالة الهاتف (قراءة فقط) لعرض SIM 1 وSIM 2 وأسماء شركات الاتصال والتحقق من VoLTE دون أي صلاحيات إضافية.",
    lastActionTitle = "نتيجة آخر إجراء",
    honestyNote = "لا يظهر التطبيق أن الرقم متاح للمكالمات على LTE ONLY إلا عند تأكيد النظام فعلياً لدعم الهاتف والشريحة وتسجيل VoLTE لدى الشركة.",
    callProtectionTitle = "حماية استقبال المكالمات أثناء 4G",
    phoneCheckLabel = "الهاتف",
    simCheckLabel = "الشريحة",
    carrierCheckLabel = "الشركة",
    incomingCallsLabel = "استقبال المكالمات الواردة",
    recommendedModeLabel = "الوضع الموصى به حالياً",
    openSafeModeButton = "فتح الوضع المتوافق الآمن",
    dataDuringCallLabel = "الإنترنت أثناء المكالمة",
    recommendedBadge = "موصى به للمكالمات",
    voLteWarningTitle = "حماية استقبال المكالمات (VoLTE)",
    voLteWarningBody = "لم يتأكد النظام من تفعيل VoLTE على الهاتف والشريحة وشركة الاتصال معاً. فرض وضع LTE ONLY قد يمنع استقبال المكالمات الواردة. نوصي باستخدام الوضع المتوافق الآمن للحفاظ على المكالمات واتصال 4G.",
    continueToSettings = "المتابعة إلى LTE ONLY",
    chooseSafeMode = "فتح الوضع المتوافق الآمن",
    openSimVoLte = "فتح إعدادات الشريحة وVoLTE",
    cancel = "إلغاء",
    modesTitle = "إعدادات أوضاع الشبكة",
    modesSubtitle = "تُعرض فقط الأوضاع المدعومة على هذا الجهاز وفق نوع الراديو المكتشف.",
    supportedModesHeader = "الأوضاع المتاحة على جهازك",
    unsupportedModesHeader = "غير مدعوم على هذا الجهاز",
    requiresVoLteBadge = "يتطلب VoLTE للمكالمات",
    callSafeBadge = "آمن لاستقبال المكالمات",
    openInSystemButton = "فتح في النظام",
    noHardwareMessage = "هذا الجهاز لا يحتوي على شريحة اتصال خلوية.",
    deviceTitle = "التوافق والإعدادات",
    oemPathTitle = "مسار النظام الموصى به",
    oemStepsTitle = "خطوات اختيار LTE only",
    oemDirectoryTitle = "دليل توافق الشركات المصنّعة",
    voLteGuideTitle = "المكالمات الواردة وخدمة VoLTE",
    carrierNotesTitle = "اختلاف الدعم بين شركات الاتصالات",
    preferencesTitle = "اللغة والمظهر",
    languageLabel = "لغة الواجهة",
    themeLabel = "السمة البصرية",
    themeDark = "داكن",
    themeLight = "فاتح",
    themeSystem = "النظام",
    voLteDialogToggle = "تنبيه حماية المكالمات قبل LTE ONLY",
    voLteDialogToggleDesc = "التحقق من VoLTE قبل فتح LTE ONLY لحماية استقبال المكالمات الواردة.",
    securityTitle = "الأمان والخصوصية والأداء",
    securityPoint1 = "بدون صلاحية Root وبدون طرق مخفية غير مستقرة.",
    securityPoint2 = "لا يوجد أي تشغيل في الخلفية أو استهلاك للبطارية.",
    securityPoint3 = "لا يجمع بيانات شخصية ولا يتصل بالإنترنت.",
    securityPoint4 = "صلاحية واحدة اختيارية لقراءة أسماء الشرائح فقط."
)

val EnglishStrings = AppStrings(
    isArabic = false,
    appTitle = "4G LTE Only Pro",
    appSubtitle = "Fast 4G LTE access with incoming call protection",
    navHome = "4G ONLY",
    navModes = "Modes",
    navDevice = "Device",
    set4gOnly = "SET 4G ONLY",
    set4gOnlyHint = "Checks VoLTE readiness before opening LTE only to protect calls",
    simSelectorTitle = "Select Target SIM",
    singleSimNote = "Single-SIM device detected — targeting the active SIM.",
    defaultDataBadge = "Data",
    defaultVoiceBadge = "Voice",
    selectedSimReminder = "Selected SIM:",
    quickActionsTitle = "System Shortcuts",
    openPhoneInfoLabel = "Phone Info",
    openMobileSettingsLabel = "Mobile Network",
    openVoLteSettingsLabel = "VoLTE / SIM",
    refreshLabel = "Refresh",
    voLteStatusTitle = "VoLTE Status",
    currentModeLabel = "Current Network",
    radioInfoAvailableLabel = "Launch Path",
    directPathAvailable = "Phone Info Ready",
    systemFallbackOnly = "System Settings Fallback",
    grantPermission = "Grant",
    permissionExplainTitle = "Show SIM Names & Carriers",
    permissionExplainBody = "Grant read-only Phone State permission to display SIM 1 / SIM 2 carrier names and check VoLTE flags. Zero extra permissions.",
    lastActionTitle = "Last Action Result",
    honestyNote = "Your number is never marked reachable on LTE ONLY unless Android genuinely confirms phone, SIM, and carrier VoLTE registration.",
    callProtectionTitle = "Incoming Call Protection on 4G",
    phoneCheckLabel = "Phone",
    simCheckLabel = "SIM",
    carrierCheckLabel = "Carrier",
    incomingCallsLabel = "Incoming Calls",
    recommendedModeLabel = "Recommended Mode",
    openSafeModeButton = "Open Compatible Safe Mode",
    dataDuringCallLabel = "Internet During Call",
    recommendedBadge = "Recommended",
    voLteWarningTitle = "Incoming Call Protection (VoLTE)",
    voLteWarningBody = "VoLTE is not confirmed active across your phone, SIM, and carrier. Forcing LTE ONLY can block incoming calls. We recommend opening a compatible mode that preserves both calls and 4G.",
    continueToSettings = "Continue to LTE ONLY",
    chooseSafeMode = "Open Compatible Safe Mode",
    openSimVoLte = "Open SIM & VoLTE Settings",
    cancel = "Cancel",
    modesTitle = "Network Mode Settings",
    modesSubtitle = "Only modes supported by your device hardware are shown as selectable.",
    supportedModesHeader = "Supported on This Device",
    unsupportedModesHeader = "Not Supported on This Device",
    requiresVoLteBadge = "Requires VoLTE for calls",
    callSafeBadge = "Call-Safe",
    openInSystemButton = "Open Settings",
    noHardwareMessage = "This device reports no cellular modem hardware.",
    deviceTitle = "Compatibility & Settings",
    oemPathTitle = "Recommended Settings Path",
    oemStepsTitle = "Steps to Select LTE only",
    oemDirectoryTitle = "Manufacturer Compatibility Guide",
    voLteGuideTitle = "Incoming Calls & VoLTE",
    carrierNotesTitle = "Carrier Support Notes",
    preferencesTitle = "Language & Appearance",
    languageLabel = "Language",
    themeLabel = "Theme",
    themeDark = "Dark",
    themeLight = "Light",
    themeSystem = "System",
    voLteDialogToggle = "Call Protection Prompt Before LTE ONLY",
    voLteDialogToggleDesc = "Verify VoLTE before opening LTE ONLY to protect incoming calls.",
    securityTitle = "Security, Privacy & Performance",
    securityPoint1 = "Zero Root required and no unstable hidden system hacks.",
    securityPoint2 = "Zero background processes and zero battery drain.",
    securityPoint3 = "Zero internet access and zero personal data collection.",
    securityPoint4 = "Single optional read-only permission for SIM labels."
)
