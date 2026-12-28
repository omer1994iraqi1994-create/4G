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
    fun `VoLTE safety warns unless IMS registration is confirmed active`() {
        val sim = SimSlotInfo(
            slotIndex = 0, subscriptionId = 1, displayName = "SIM 1",
            carrierName = "Asiacell", mcc = "418", mnc = "05",
            isDefaultData = true, isDefaultVoice = true
        )

        val restricted = VoiceCallProtectionEngine.assess(
            DeviceSnapshot(hasPhoneStatePermission = true, imsRegistered = null, volTeConfigSupported = true),
            sim
        )
        assertEquals(VerificationStatus.SUPPORTED_UNVERIFIED, restricted.status)
        assertTrue(restricted.isCallRiskyOnLteOnly)

        val inactive = VoiceCallProtectionEngine.assess(
            DeviceSnapshot(hasPhoneStatePermission = true, imsRegistered = false, volTeConfigSupported = true),
            sim
        )
        assertEquals(VerificationStatus.VERIFIED_INACTIVE, inactive.status)
        assertTrue(inactive.isCallRiskyOnLteOnly)

        val confirmed = VoiceCallProtectionEngine.assess(
            DeviceSnapshot(hasPhoneStatePermission = true, imsRegistered = true, volTeConfigSupported = true),
            sim
        )
        assertEquals(VerificationStatus.VERIFIED_ACTIVE, confirmed.status)
        assertFalse(confirmed.isCallRiskyOnLteOnly)
    }

    @Test
    fun `carrier intelligence recognizes Asiacell Zain and Korek`() {
        assertEquals("asiacell", CarrierIntelligence.resolve("Asiacell", "418", "05").id)
        assertEquals("zain_iq", CarrierIntelligence.resolve("Zain Iraq", "418", "20").id)
        assertEquals("korek", CarrierIntelligence.resolve("Korek", "418", "40").id)
    }
}
