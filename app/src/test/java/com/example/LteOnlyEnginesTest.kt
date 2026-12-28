package com.example

import com.example.domain.engine.CarrierIntelligence
import com.example.domain.engine.DeviceCompatibilityEngine
import com.example.domain.engine.NetworkModesEngine
import com.example.domain.engine.VoiceCallProtectionEngine
import com.example.domain.model.DeviceSnapshot
import com.example.domain.model.NetworkModeId
import com.example.domain.model.RadioFamily
import com.example.domain.model.SimSlotInfo
import com.example.domain.model.VerificationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LteOnlyEnginesTest {

    @Test
    fun `compatibility engine supports all 10 requested phone brands`() {
        val brands = listOf(
            "Samsung", "Xiaomi", "Redmi", "POCO", "OPPO",
            "Realme", "Vivo", "Motorola", "Nokia", "OnePlus"
        )
        brands.forEach { brand ->
            val profile = DeviceCompatibilityEngine.evaluate(
                manufacturer = brand,
                brand = brand,
                model = "$brand Test",
                androidRelease = "14",
                sdkInt = 34
            )
            assertEquals("Expected match for $brand", brand.lowercase(), profile.brandKey)
            assertTrue(profile.pathSummaryEn.isNotBlank())
            assertTrue(profile.pathSummaryAr.isNotBlank())
            assertTrue(profile.stepsToSelectLteEn.isNotBlank())
            assertTrue(profile.stepsToSelectLteAr.isNotBlank())
            assertTrue(profile.preferredSettingsComponents.isNotEmpty())
        }
    }

    @Test
    fun `generic fallback works for unknown manufacturers`() {
        val profile = DeviceCompatibilityEngine.evaluate(
            manufacturer = "UnknownBrand",
            brand = "UnknownBrand",
            model = "X1",
            androidRelease = "15",
            sdkInt = 35
        )
        assertEquals("generic", profile.brandKey)
        assertTrue(profile.preferredSettingsComponents.isNotEmpty())
    }

    @Test
    fun `network modes exclude LTE_CDMA on GSM-only phones`() {
        val gsmSnapshot = DeviceSnapshot(
            hasTelephonyHardware = true,
            phoneRadioFamily = RadioFamily.GSM,
            supportsCdma = false
        )
        val modes = NetworkModesEngine.buildModes(gsmSnapshot)
        val cdma = modes.first { it.id == NetworkModeId.LTE_CDMA }
        assertFalse(cdma.isSupportedOnDevice)
        assertTrue(modes.first { it.id == NetworkModeId.LTE_ONLY }.isSupportedOnDevice)
        assertTrue(modes.first { it.id == NetworkModeId.LTE_WCDMA }.isSupportedOnDevice)
        assertTrue(modes.first { it.id == NetworkModeId.LTE_GSM }.isSupportedOnDevice)
        assertTrue(modes.first { it.id == NetworkModeId.LTE_GSM_WCDMA }.isSupportedOnDevice)
        assertTrue(modes.first { it.id == NetworkModeId.AUTOMATIC }.isSupportedOnDevice)
    }

    @Test
    fun `network modes include LTE_CDMA on CDMA-capable phones`() {
        val cdmaSnapshot = DeviceSnapshot(
            hasTelephonyHardware = true,
            phoneRadioFamily = RadioFamily.BOTH,
            supportsCdma = true
        )
        val supported = NetworkModesEngine.supportedOnly(cdmaSnapshot)
        assertTrue(supported.any { it.id == NetworkModeId.LTE_CDMA })
        assertEquals(6, supported.size)
    }

    @Test
    fun `no modes are marked supported when device lacks cellular modem`() {
        val tabletSnapshot = DeviceSnapshot(
            hasTelephonyHardware = false,
            phoneRadioFamily = RadioFamily.NONE
        )
        assertTrue(NetworkModesEngine.supportedOnly(tabletSnapshot).isEmpty())
    }

    @Test
    fun `VoLTE safety checks phone SIM carrier independently and never falsely marks calls reachable`() {
        val sim = SimSlotInfo(
            slotIndex = 0, subscriptionId = 1, displayName = "SIM 1",
            carrierName = "Asiacell", mcc = "418", mnc = "05",
            isDefaultData = true, isDefaultVoice = true,
            voLteStatus = VerificationStatus.SUPPORTED_UNVERIFIED
        )

        // Restricted IMS -> NOT confirmed reachable, recommends LTE_GSM_WCDMA on GSM phones
        val restricted = VoiceCallProtectionEngine.assess(
            DeviceSnapshot(
                hasTelephonyHardware = true, isVoiceCapable = true,
                hasPhoneStatePermission = true, simReady = true,
                phoneRadioFamily = RadioFamily.GSM,
                imsRegistered = null, volTeConfigSupported = true, sdkInt = 34
            ),
            sim
        )
        assertEquals(VerificationStatus.VERIFIED_ACTIVE, restricted.deviceVoLteStatus)
        assertEquals(VerificationStatus.SUPPORTED_UNVERIFIED, restricted.simVoLteStatus)
        assertEquals(VerificationStatus.SYSTEM_RESTRICTED, restricted.carrierVoLteStatus)
        assertEquals(VerificationStatus.SYSTEM_RESTRICTED, restricted.incomingCallsReachableStatus)
        assertFalse(restricted.canSafelyUseLteOnly)
        assertTrue(restricted.isCallRiskyOnLteOnly)
        assertEquals(NetworkModeId.LTE_GSM_WCDMA, restricted.recommendedModeId)

        // Inactive IMS -> NOT reachable on LTE ONLY
        val inactive = VoiceCallProtectionEngine.assess(
            DeviceSnapshot(
                hasTelephonyHardware = true, isVoiceCapable = true,
                hasPhoneStatePermission = true, simReady = true,
                phoneRadioFamily = RadioFamily.GSM,
                imsRegistered = false, volTeConfigSupported = true, sdkInt = 34
            ),
            sim
        )
        assertEquals(VerificationStatus.VERIFIED_INACTIVE, inactive.incomingCallsReachableStatus)
        assertFalse(inactive.canSafelyUseLteOnly)
        assertEquals(NetworkModeId.LTE_GSM_WCDMA, inactive.recommendedModeId)

        // Absent SIM -> NOT reachable
        val noSim = VoiceCallProtectionEngine.assess(
            DeviceSnapshot(
                hasTelephonyHardware = true, isVoiceCapable = true,
                hasPhoneStatePermission = true, simReady = false,
                phoneRadioFamily = RadioFamily.GSM,
                imsRegistered = true, volTeConfigSupported = true, sdkInt = 34
            ),
            null
        )
        assertEquals(VerificationStatus.VERIFIED_INACTIVE, noSim.simVoLteStatus)
        assertEquals(VerificationStatus.VERIFIED_INACTIVE, noSim.incomingCallsReachableStatus)
        assertFalse(noSim.canSafelyUseLteOnly)

        // Airplane mode -> NOT reachable
        val airplane = VoiceCallProtectionEngine.assess(
            DeviceSnapshot(
                hasTelephonyHardware = true, isVoiceCapable = true,
                hasPhoneStatePermission = true, simReady = true,
                isAirplaneModeOn = true, phoneRadioFamily = RadioFamily.GSM,
                imsRegistered = true, volTeConfigSupported = true, sdkInt = 34
            ),
            sim
        )
        assertEquals(VerificationStatus.VERIFIED_INACTIVE, airplane.incomingCallsReachableStatus)
        assertFalse(airplane.canSafelyUseLteOnly)

        // Non-voice tablet -> UNSUPPORTED
        val tablet = VoiceCallProtectionEngine.assess(
            DeviceSnapshot(
                hasTelephonyHardware = false, isVoiceCapable = false,
                hasPhoneStatePermission = true, simReady = false,
                phoneRadioFamily = RadioFamily.NONE
            ),
            null
        )
        assertEquals(VerificationStatus.UNSUPPORTED, tablet.incomingCallsReachableStatus)
        assertFalse(tablet.canSafelyUseLteOnly)

        // All three factors confirmed active -> VERIFIED_ACTIVE & safe for LTE ONLY with 4G data continuity!
        val confirmedSim = sim.copy(voLteStatus = VerificationStatus.VERIFIED_ACTIVE)
        val confirmed = VoiceCallProtectionEngine.assess(
            DeviceSnapshot(
                hasTelephonyHardware = true, isVoiceCapable = true,
                hasPhoneStatePermission = true, simReady = true,
                phoneRadioFamily = RadioFamily.GSM,
                imsRegistered = true, volTeConfigSupported = true,
                carrierVolTeConfigEnabled = true, sdkInt = 34
            ),
            confirmedSim
        )
        assertEquals(VerificationStatus.VERIFIED_ACTIVE, confirmed.deviceVoLteStatus)
        assertEquals(VerificationStatus.VERIFIED_ACTIVE, confirmed.simVoLteStatus)
        assertEquals(VerificationStatus.VERIFIED_ACTIVE, confirmed.carrierVoLteStatus)
        assertEquals(VerificationStatus.VERIFIED_ACTIVE, confirmed.incomingCallsReachableStatus)
        assertTrue(confirmed.canSafelyUseLteOnly)
        assertFalse(confirmed.isCallRiskyOnLteOnly)
        assertEquals(NetworkModeId.LTE_ONLY, confirmed.recommendedModeId)
        assertTrue(confirmed.dataDuringCallEn.contains("4G internet stays active"))
        assertTrue(confirmed.dataDuringCallAr.contains("4G"))
    }

    @Test
    fun `carrier intelligence recognizes Asiacell Zain and Korek`() {
        assertEquals("asiacell", CarrierIntelligence.resolve("Asiacell", "418", "05").id)
        assertEquals("zain_iq", CarrierIntelligence.resolve("Zain Iraq", "418", "20").id)
        assertEquals("korek", CarrierIntelligence.resolve("Korek", "418", "40").id)
    }
}
