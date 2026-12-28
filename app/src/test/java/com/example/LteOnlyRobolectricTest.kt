package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.prefs.SettingsStore
import com.example.domain.engine.DeviceCompatibilityEngine
import com.example.domain.model.AppLanguage
import com.example.domain.model.NetworkModeId
import com.example.domain.model.SimSlotInfo
import com.example.domain.model.ThemePreference
import com.example.platform.SystemSettingsLauncher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LteOnlyRobolectricTest {

    @Test
    fun `app name matches 4G LTE Only Pro`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("4G LTE Only Pro", context.getString(R.string.app_name))
    }

    @Test
    fun `settings store persists language theme VoLTE warning and SIM slot`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = SettingsStore(context)
        store.update {
            it.copy(
                language = AppLanguage.ENGLISH,
                themePreference = ThemePreference.LIGHT,
                showVoLteWarningBeforeLteOnly = false,
                selectedSimSlotIndex = 1
            )
        }
        val reloaded = SettingsStore(context).settings.value
        assertEquals(AppLanguage.ENGLISH, reloaded.language)
        assertEquals(ThemePreference.LIGHT, reloaded.themePreference)
        assertFalse(reloaded.showVoLteWarningBeforeLteOnly)
        assertEquals(1, reloaded.selectedSimSlotIndex)
    }

    @Test
    fun `system launcher returns honest outcome without crashing when handlers are absent`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val oem = DeviceCompatibilityEngine.evaluate(manufacturer = "Samsung", brand = "Samsung", model = "S24", sdkInt = 34)
        val sim = SimSlotInfo(
            slotIndex = 1, subscriptionId = 2, displayName = "SIM 2",
            carrierName = "Zain Iraq", mcc = "418", mnc = "20",
            isDefaultData = true, isDefaultVoice = false
        )
        val outcome = SystemSettingsLauncher.openForNetworkMode(
            context = context,
            modeId = NetworkModeId.LTE_ONLY,
            selectedSim = sim,
            oemProfile = oem,
            preferDirectRadioInfo = true
        )
        assertEquals("LTE only", outcome.targetModeLabel)
        assertTrue(outcome.targetSimLabel.contains("SIM 2"))
        assertTrue(outcome.titleEn.isNotBlank())
        assertTrue(outcome.titleAr.isNotBlank())
    }
}
