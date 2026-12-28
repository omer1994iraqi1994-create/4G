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

    companion object {
        fun forLanguage(language: AppLanguage): AppStrings =
            if (language == AppLanguage.ARABIC) ArabicStrings else EnglishStrings
    }
}

val ArabicStrings = AppStrings(
    isArabic = true,
    appTitle = "4G LTE Only Pro",
    appSubtitle = "وصول سريع وآمن إلى إعدادات شبكة 4G LTE ONLY",
    navHome = "4G ONLY",
    navModes = "الأوضاع",
    navDevice = "الجهاز",
    set4gOnly = "SET 4G ONLY",
    set4gOnlyHint = "اضغط لفتح معلومات الهاتف واختيار وضع LTE only",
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
    honestyNote = "لا يقوم التطبيق بتغيير نوع الشبكة بصمت أو بدون علمك؛ بل يفتح لك شاشة النظام الصحيحة حسب نوع هاتفك وإصدار Android لتختار الوضع بأمان.",
    voLteWarningTitle = "تنبيه حماية المكالمات (VoLTE)",
    voLteWarningBody = "لم يؤكد النظام تفعيل VoLTE على الشريحة المحددة. اختيار «LTE only» قد يمنع استقبال وإجراء المكالمات الصوتية العادية. هل تفضل المتابعة أم اختيار وضع آمن مثل LTE/WCDMA؟",
    continueToSettings = "فتح الإعدادات على أي حال",
    chooseSafeMode = "استخدام LTE/WCDMA الآمن",
    openSimVoLte = "فتح إعدادات الشريحة وVoLTE",
    cancel = "إلغاء",
    modesTitle = "إعدادات أوضاع الشبكة",
    modesSubtitle = "تُعرض فقط الأوضاع المدعومة على هذا الجهاز وفق نوع الراديو المكتشف.",
    supportedModesHeader = "الأوضاع المتاحة على جهازك",
    unsupportedModesHeader = "غير مدعوم على هذا الجهاز",
    requiresVoLteBadge = "يتطلب VoLTE للمكالمات",
    callSafeBadge = "آمن للمكالمات",
    openInSystemButton = "فتح في النظام",
    noHardwareMessage = "هذا الجهاز لا يحتوي على شريحة اتصال خلوية.",
    deviceTitle = "التوافق والإعدادات",
    oemPathTitle = "مسار النظام الموصى به",
    oemStepsTitle = "خطوات اختيار LTE only",
    oemDirectoryTitle = "دليل توافق الشركات المصنّعة",
    voLteGuideTitle = "المكالمات وخدمة VoLTE",
    carrierNotesTitle = "اختلاف الدعم بين شركات الاتصالات",
    preferencesTitle = "اللغة والمظهر",
    languageLabel = "لغة الواجهة",
    themeLabel = "السمة البصرية",
    themeDark = "داكن",
    themeLight = "فاتح",
    themeSystem = "النظام",
    voLteDialogToggle = "تنبيه المكالمات قبل LTE ONLY",
    voLteDialogToggleDesc = "عرض تحذير لطيف عند عدم تأكيد VoLTE لحماية المكالمات الواردة والصادرة.",
    securityTitle = "الأمان والخصوصية والأداء",
    securityPoint1 = "بدون صلاحية Root وبدون طرق مخفية غير مستقرة.",
    securityPoint2 = "لا يوجد أي تشغيل في الخلفية أو استهلاك للبطارية.",
    securityPoint3 = "لا يجمع بيانات شخصية ولا يتصل بالإنترنت.",
    securityPoint4 = "صلاحية واحدة اختيارية لقراءة أسماء الشرائح فقط."
)

val EnglishStrings = AppStrings(
    isArabic = false,
    appTitle = "4G LTE Only Pro",
    appSubtitle = "Fast, safe access to 4G LTE ONLY network settings",
    navHome = "4G ONLY",
    navModes = "Modes",
    navDevice = "Device",
    set4gOnly = "SET 4G ONLY",
    set4gOnlyHint = "Tap to open Phone Information and pick LTE only",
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
    honestyNote = "This app never silently alters your network or fakes changes. It opens the correct Android settings path for your phone so you can choose safely.",
    voLteWarningTitle = "Voice Call Safety Notice (VoLTE)",
    voLteWarningBody = "Android has not confirmed VoLTE is active on this SIM. Choosing 'LTE only' may prevent incoming and outgoing voice calls. Continue, or pick a call-safe mode like LTE/WCDMA?",
    continueToSettings = "Open Settings Anyway",
    chooseSafeMode = "Use Call-Safe LTE/WCDMA",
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
    voLteGuideTitle = "Voice Calls & VoLTE",
    carrierNotesTitle = "Carrier Support Notes",
    preferencesTitle = "Language & Appearance",
    languageLabel = "Language",
    themeLabel = "Theme",
    themeDark = "Dark",
    themeLight = "Light",
    themeSystem = "System",
    voLteDialogToggle = "VoLTE Call Safety Prompt",
    voLteDialogToggleDesc = "Warn before opening LTE ONLY when VoLTE is not confirmed active.",
    securityTitle = "Security, Privacy & Performance",
    securityPoint1 = "Zero Root required and no unstable hidden system hacks.",
    securityPoint2 = "Zero background processes and zero battery drain.",
    securityPoint3 = "Zero internet access and zero personal data collection.",
    securityPoint4 = "Single optional read-only permission for SIM labels."
)
