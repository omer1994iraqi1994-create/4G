package com.example.platform

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import com.example.domain.model.DeviceSnapshot
import com.example.domain.model.RadioFamily
import com.example.domain.model.SimSlotInfo
import com.example.domain.model.VerificationStatus

/**
 * Lightweight, zero-background-thread reader for SIM slots, carrier names,
 * radio family (GSM/CDMA), and guarded VoLTE/IMS verification.
 * Reads ONLY on demand when app opens, resumes, or user refreshes.
 */
class RealTelephonyMonitor(private val context: Context) {

    private val appContext = context.applicationContext
    private val telephonyManager =
        appContext.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
    private val subscriptionManager =
        appContext.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager

    @SuppressLint("MissingPermission")
    fun readSnapshot(): DeviceSnapshot {
        val hasTelephony = appContext.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY)
        val hasPhoneState = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
        val hasCdmaFeature = appContext.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY_CDMA)
        val airplaneOn = runCatching {
            Settings.Global.getInt(appContext.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
        }.getOrDefault(false)

        val tm = telephonyManager
        val isVoiceCapable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            runCatching { tm?.isVoiceCapable ?: hasTelephony }.getOrDefault(hasTelephony)
        } else {
            hasTelephony
        }
        val simReady: Boolean? = runCatching {
            when (tm?.simState) {
                TelephonyManager.SIM_STATE_READY -> true
                TelephonyManager.SIM_STATE_ABSENT,
                TelephonyManager.SIM_STATE_PIN_REQUIRED,
                TelephonyManager.SIM_STATE_PUK_REQUIRED,
                TelephonyManager.SIM_STATE_NETWORK_LOCKED,
                TelephonyManager.SIM_STATE_PERM_DISABLED,
                TelephonyManager.SIM_STATE_CARD_IO_ERROR,
                TelephonyManager.SIM_STATE_CARD_RESTRICTED -> false
                else -> null
            }
        }.getOrNull()

        val phoneRadio = mapPhoneType(
            runCatching { tm?.phoneType ?: TelephonyManager.PHONE_TYPE_NONE }.getOrDefault(TelephonyManager.PHONE_TYPE_NONE),
            hasCdmaFeature
        )

        val carrierName = runCatching {
            tm?.networkOperatorName?.takeIf { it.isNotBlank() }
                ?: tm?.simOperatorName?.takeIf { it.isNotBlank() }
                ?: ""
        }.getOrDefault("")

        val opCode = runCatching {
            tm?.networkOperator?.takeIf { it.length >= 5 }
                ?: tm?.simOperator?.takeIf { it.length >= 5 }
        }.getOrNull()

        val mcc = opCode?.take(3)
        val mnc = opCode?.drop(3)

        val rawNetworkType = readRawDataNetworkType(tm, hasPhoneState)
        val currentLabel = mapNetworkLabel(rawNetworkType, airplaneOn)

        val defaultDataSubId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            runCatching {
                SubscriptionManager.getDefaultDataSubscriptionId()
                    .takeIf { it != SubscriptionManager.INVALID_SUBSCRIPTION_ID }
            }.getOrNull()
        } else null

        val defaultVoiceSubId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            runCatching {
                SubscriptionManager.getDefaultVoiceSubscriptionId()
                    .takeIf { it != SubscriptionManager.INVALID_SUBSCRIPTION_ID }
            }.getOrNull()
        } else null

        val sims = readSimSlots(hasPhoneState, defaultDataSubId, defaultVoiceSubId, hasCdmaFeature)

        return DeviceSnapshot(
            hasTelephonyHardware = hasTelephony,
            isVoiceCapable = isVoiceCapable,
            hasPhoneStatePermission = hasPhoneState,
            simReady = simReady,
            sims = sims,
            defaultDataSubId = defaultDataSubId,
            defaultVoiceSubId = defaultVoiceSubId,
            phoneRadioFamily = phoneRadio,
            supportsCdma = hasCdmaFeature || phoneRadio == RadioFamily.CDMA || phoneRadio == RadioFamily.BOTH,
            isAirplaneModeOn = airplaneOn,
            carrierName = carrierName,
            mcc = mcc,
            mnc = mnc,
            imsRegistered = readImsRegisteredSafely(tm),
            volTeConfigSupported = readVoLteSupportedFlagSafely(tm),
            carrierVolTeConfigEnabled = readCarrierVoLteConfigSafely(defaultVoiceSubId ?: defaultDataSubId),
            currentNetworkLabel = currentLabel,
            radioInfoResolvable = SystemSettingsLauncher.isRadioInfoResolvable(appContext),
            manufacturer = Build.MANUFACTURER.orEmpty(),
            brand = Build.BRAND.orEmpty(),
            model = Build.MODEL.orEmpty(),
            androidRelease = Build.VERSION.RELEASE.orEmpty(),
            sdkInt = Build.VERSION.SDK_INT
        )
    }

    @SuppressLint("MissingPermission")
    private fun readSimSlots(
        hasPhoneState: Boolean,
        defaultDataSubId: Int?,
        defaultVoiceSubId: Int?,
        hasCdmaFeature: Boolean
    ): List<SimSlotInfo> {
        val subMgr = subscriptionManager
        if (!hasPhoneState || subMgr == null) return emptyList()

        return runCatching {
            val active: List<SubscriptionInfo> = subMgr.activeSubscriptionInfoList.orEmpty()
            active.sortedBy { it.simSlotIndex }.map { info ->
                val subTm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    runCatching { telephonyManager?.createForSubscriptionId(info.subscriptionId) }.getOrNull()
                } else null

                val mccStr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    info.mccString
                } else {
                    @Suppress("DEPRECATION")
                    info.mcc.takeIf { it > 0 }?.toString()
                }
                val mncStr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    info.mncString
                } else {
                    @Suppress("DEPRECATION")
                    info.mnc.takeIf { it > 0 }?.toString()
                }

                val subRadio = mapPhoneType(
                    runCatching { subTm?.phoneType ?: TelephonyManager.PHONE_TYPE_NONE }.getOrDefault(TelephonyManager.PHONE_TYPE_NONE),
                    hasCdmaFeature
                )
                val subLabel = mapNetworkLabel(readRawDataNetworkType(subTm ?: telephonyManager, true), false)
                val ims = readImsRegisteredSafely(subTm ?: telephonyManager)
                val voLteStatus = when (ims) {
                    true -> VerificationStatus.VERIFIED_ACTIVE
                    false -> VerificationStatus.VERIFIED_INACTIVE
                    null -> VerificationStatus.SYSTEM_RESTRICTED
                }

                SimSlotInfo(
                    slotIndex = info.simSlotIndex,
                    subscriptionId = info.subscriptionId,
                    displayName = info.displayName?.toString().orEmpty().ifBlank { "SIM ${info.simSlotIndex + 1}" },
                    carrierName = info.carrierName?.toString().orEmpty().ifBlank { "SIM ${info.simSlotIndex + 1}" },
                    mcc = mccStr,
                    mnc = mncStr,
                    isDefaultData = defaultDataSubId != null && info.subscriptionId == defaultDataSubId,
                    isDefaultVoice = defaultVoiceSubId != null && info.subscriptionId == defaultVoiceSubId,
                    radioFamily = subRadio,
                    currentNetworkLabel = subLabel,
                    voLteStatus = voLteStatus
                )
            }
        }.getOrDefault(emptyList())
    }

    @SuppressLint("MissingPermission")
    private fun readRawDataNetworkType(tm: TelephonyManager?, hasPhoneState: Boolean): Int {
        if (tm == null) return TelephonyManager.NETWORK_TYPE_UNKNOWN
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N &&
                (hasPhoneState || Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            ) {
                tm.dataNetworkType
            } else {
                @Suppress("DEPRECATION")
                tm.networkType
            }
        }.getOrDefault(TelephonyManager.NETWORK_TYPE_UNKNOWN)
    }

    private fun readImsRegisteredSafely(tm: TelephonyManager?): Boolean? {
        if (tm == null) return null
        return runCatching {
            tm.javaClass.getMethod("isImsRegistered").invoke(tm) as? Boolean
        }.getOrNull()
    }

    private fun readVoLteSupportedFlagSafely(tm: TelephonyManager?): Boolean? {
        if (tm == null) return null
        return runCatching {
            tm.javaClass.getMethod("isVolteAvailable").invoke(tm) as? Boolean
        }.getOrNull()
    }

    /**
     * Reads CarrierConfigManager.KEY_CARRIER_VOLTE_AVAILABLE_BOOL only if OS permits read-only access.
     * Returns null when restricted (never assumes true!).
     */
    @SuppressLint("MissingPermission")
    private fun readCarrierVoLteConfigSafely(subId: Int?): Boolean? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return null
        return runCatching {
            val ccm = appContext.getSystemService(Context.CARRIER_CONFIG_SERVICE) as? android.telephony.CarrierConfigManager
                ?: return@runCatching null
            val bundle = if (subId != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                ccm.getConfigForSubId(subId)
            } else {
                ccm.config
            } ?: return@runCatching null
            if (bundle.containsKey(android.telephony.CarrierConfigManager.KEY_CARRIER_VOLTE_AVAILABLE_BOOL)) {
                bundle.getBoolean(android.telephony.CarrierConfigManager.KEY_CARRIER_VOLTE_AVAILABLE_BOOL)
            } else {
                null
            }
        }.getOrNull()
    }

    private fun mapPhoneType(phoneType: Int, hasCdmaFeature: Boolean): RadioFamily = when (phoneType) {
        TelephonyManager.PHONE_TYPE_GSM -> if (hasCdmaFeature) RadioFamily.BOTH else RadioFamily.GSM
        TelephonyManager.PHONE_TYPE_CDMA -> RadioFamily.CDMA
        TelephonyManager.PHONE_TYPE_NONE -> if (hasCdmaFeature) RadioFamily.CDMA else RadioFamily.NONE
        else -> if (hasCdmaFeature) RadioFamily.BOTH else RadioFamily.UNKNOWN
    }

    private fun mapNetworkLabel(raw: Int, airplaneOn: Boolean): String {
        if (airplaneOn) return "Airplane"
        return when (raw) {
            TelephonyManager.NETWORK_TYPE_NR -> "5G NR"
            TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
            19 -> "4G+ LTE"
            TelephonyManager.NETWORK_TYPE_HSPAP,
            TelephonyManager.NETWORK_TYPE_HSPA,
            TelephonyManager.NETWORK_TYPE_HSDPA,
            TelephonyManager.NETWORK_TYPE_HSUPA -> "3G H+"
            TelephonyManager.NETWORK_TYPE_UMTS -> "3G"
            TelephonyManager.NETWORK_TYPE_EDGE,
            TelephonyManager.NETWORK_TYPE_GPRS -> "2G"
            else -> ""
        }
    }
}
