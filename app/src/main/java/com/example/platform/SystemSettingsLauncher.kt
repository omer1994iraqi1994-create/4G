package com.example.platform

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.example.domain.model.LaunchOutcome
import com.example.domain.model.LaunchOutcomeType
import com.example.domain.model.NetworkModeId
import com.example.domain.model.OemCompatibilityProfile
import com.example.domain.model.SimSlotInfo

/**
 * Safe, non-root, OEM-aware launcher for Phone Information (RadioInfo) and Mobile Network Settings.
 * Always reports truthfully which system screen opened and NEVER claims it forced LTE ONLY silently.
 */
object SystemSettingsLauncher {

    private const val EXTRA_SUB_ID = "android.provider.extra.SUB_ID"
    private const val EXTRA_PHONE_SLOT = "phone_id"

    fun isRadioInfoResolvable(context: Context): Boolean {
        val pm = context.packageManager
        return radioInfoIntents().any { it.resolveActivity(pm) != null }
    }

    /**
     * Primary action for SET 4G ONLY and mode selection buttons.
     * Priority:
     * 1) Direct Phone Information (RadioInfo) if resolvable on this Android/OEM build.
     * 2) Known OEM Mobile Network Settings component.
     * 3) Standard Android Mobile Network Settings / Data Roaming / Wireless / General Settings.
     */
    fun openForNetworkMode(
        context: Context,
        modeId: NetworkModeId,
        selectedSim: SimSlotInfo?,
        oemProfile: OemCompatibilityProfile,
        preferDirectRadioInfo: Boolean = true
    ): LaunchOutcome {
        val simLabel = selectedSim?.let { "SIM ${it.slotIndex + 1} (${it.carrierName})" } ?: "Default SIM"
        val modeLabel = modeId.systemMenuLabel
        val phoneHintEn = selectedSim?.let { "Select Phone ${it.slotIndex} (${it.carrierName})" } ?: "Confirm the right SIM"
        val phoneHintAr = selectedSim?.let { "اختر Phone ${it.slotIndex} (${it.carrierName})" } ?: "تأكد من الشريحة الصحيحة"

        val pm = context.packageManager

        // 1. Try Phone Information (RadioInfo) directly when requested & available
        if (preferDirectRadioInfo) {
            val matchedRadio = radioInfoIntents().firstOrNull { it.resolveActivity(pm) != null }
            if (matchedRadio != null) {
                attachSimExtras(matchedRadio, selectedSim)
                val ok = tryLaunch(context, matchedRadio)
                if (ok) {
                    return LaunchOutcome(
                        type = LaunchOutcomeType.OPENED_RADIO_INFO,
                        targetModeLabel = modeLabel,
                        targetSimLabel = simLabel,
                        titleEn = "Opened Phone Information",
                        titleAr = "تم فتح معلومات الهاتف (RadioInfo)",
                        detailEn = "$phoneHintEn, then pick '$modeLabel' manually inside Set Preferred Network Type. Android prevents apps from changing this silently.",
                        detailAr = "$phoneHintAr، ثم اختر «$modeLabel» يدوياً من قائمة نوع الشبكة المفضل. لا يسمح أندرويد بالتغيير الصامت."
                    )
                }
            }
        }

        // 2. Try known OEM-specific Mobile Network Settings component
        for (comp in oemProfile.preferredSettingsComponents) {
            val oemIntent = Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName(comp.packageName, comp.className)
            }
            if (oemIntent.resolveActivity(pm) != null) {
                attachSimExtras(oemIntent, selectedSim)
                if (tryLaunch(context, oemIntent)) {
                    return LaunchOutcome(
                        type = LaunchOutcomeType.OPENED_OEM_SETTINGS,
                        targetModeLabel = modeLabel,
                        targetSimLabel = simLabel,
                        titleEn = "Opened ${oemProfile.displayName} Network Settings",
                        titleAr = "تم فتح إعدادات شبكة ${oemProfile.displayName}",
                        detailEn = "Phone Information is restricted on this device. $phoneHintEn and choose '$modeLabel' if listed. No automatic change was made.",
                        detailAr = "شاشة معلومات الهاتف مقيدة على هذا الجهاز. $phoneHintAr واختر «$modeLabel» إن ظهر. لم يتم تغيير الشبكة تلقائياً."
                    )
                }
            }
        }

        // 3. Standard Android Mobile Network Settings fallback
        val standardIntents = listOf(
            LaunchOutcomeType.OPENED_MOBILE_SETTINGS to Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS),
            LaunchOutcomeType.OPENED_SIM_SETTINGS to Intent(Settings.ACTION_DATA_ROAMING_SETTINGS),
            LaunchOutcomeType.OPENED_GENERAL_SETTINGS to Intent(Settings.ACTION_WIRELESS_SETTINGS),
            LaunchOutcomeType.OPENED_GENERAL_SETTINGS to Intent(Settings.ACTION_SETTINGS)
        )

        for ((type, intent) in standardIntents) {
            if (intent.resolveActivity(pm) != null) {
                attachSimExtras(intent, selectedSim)
                if (tryLaunch(context, intent)) {
                    return LaunchOutcome(
                        type = type,
                        targetModeLabel = modeLabel,
                        targetSimLabel = simLabel,
                        titleEn = "Opened System Network Settings",
                        titleAr = "تم فتح إعدادات الشبكة في النظام",
                        detailEn = "Direct LTE menu is restricted on this Android build. $phoneHintEn inside system settings and select the best LTE option available.",
                        detailAr = "القائمة المباشرة مقيدة على إصدار أندرويد الحالي. $phoneHintAr داخل إعدادات النظام واختر أعلى خيار LTE متاح."
                    )
                }
            }
        }

        return LaunchOutcome(
            type = LaunchOutcomeType.FAILED_NO_HANDLER,
            targetModeLabel = modeLabel,
            targetSimLabel = simLabel,
            titleEn = "No Settings Screen Found",
            titleAr = "تعذر العثور على شاشة الإعدادات",
            detailEn = "Please open Android Settings > Mobile Network manually on your device.",
            detailAr = "يرجى فتح إعدادات أندرويد > شبكة الجوال يدوياً على جهازك."
        )
    }

    fun openSimAndVoLteSettings(context: Context, selectedSim: SimSlotInfo?): Boolean {
        val candidates = buildList {
            add(Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS))
            add(Intent(Settings.ACTION_DATA_ROAMING_SETTINGS))
            add(Intent(Settings.ACTION_WIRELESS_SETTINGS))
            add(Intent(Settings.ACTION_SETTINGS))
        }
        val pm = context.packageManager
        for (intent in candidates) {
            if (intent.resolveActivity(pm) != null) {
                attachSimExtras(intent, selectedSim)
                if (tryLaunch(context, intent)) return true
            }
        }
        return false
    }

    private fun attachSimExtras(intent: Intent, sim: SimSlotInfo?) {
        if (sim == null) return
        if (sim.subscriptionId > 0) {
            intent.putExtra(EXTRA_SUB_ID, sim.subscriptionId)
            intent.putExtra("subscription", sim.subscriptionId)
        }
        intent.putExtra(EXTRA_PHONE_SLOT, sim.slotIndex)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            intent.putExtra("android.telephony.extra.SUBSCRIPTION_INDEX", sim.subscriptionId)
        }
    }

    private fun radioInfoIntents(): List<Intent> = listOf(
        Intent(Intent.ACTION_MAIN).apply {
            component = ComponentName("com.android.phone", "com.android.phone.settings.RadioInfo")
        },
        Intent(Intent.ACTION_MAIN).apply {
            component = ComponentName("com.android.settings", "com.android.settings.RadioInfo")
        },
        Intent(Intent.ACTION_MAIN).apply {
            component = ComponentName("com.android.settings", "com.android.settings.TestingSettings")
        }
    )

    private fun tryLaunch(context: Context, intent: Intent): Boolean {
        return runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
