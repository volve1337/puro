/*
 * YumaPlayer (2026) | Original work by MuwMix
 * GPL-3.0 License | Contributors: see git history
 */

package re.muwmix.yuma.ui.screens.settings.graphics

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import re.muwmix.yuma.constants.BlurNavBarKey
import re.muwmix.yuma.constants.BlurRadiusKey
import re.muwmix.yuma.constants.CustomThemeColorKey
import re.muwmix.yuma.constants.DotMatrixAccentsKey
import re.muwmix.yuma.constants.DynamicThemeKey
import re.muwmix.yuma.constants.ForceHighRefreshRateKey
import re.muwmix.yuma.constants.GraphicsPresetAppliedKey
import re.muwmix.yuma.constants.HomeBackgroundParallaxEnabledKey
import re.muwmix.yuma.constants.HomeBackgroundStyle
import re.muwmix.yuma.constants.HomeBackgroundStyleKey
import re.muwmix.yuma.constants.PuroBrandThemeHex
import re.muwmix.yuma.constants.PuroTuningAppliedKey
import re.muwmix.yuma.constants.TransitionBlurKey

enum class GraphicsPreset(
    val blurNavBar: Boolean,
    val blurRadius: Float,
    val homeBackgroundStyle: HomeBackgroundStyle,
    val parallaxEnabled: Boolean,
    val forceHighRefreshRate: Boolean,
) {
    LOW(
        blurNavBar = false,
        blurRadius = 0f,
        homeBackgroundStyle = HomeBackgroundStyle.TONAL,
        parallaxEnabled = false,
        forceHighRefreshRate = false,
    ),
    MEDIUM(
        blurNavBar = false,
        blurRadius = 16f,
        homeBackgroundStyle = HomeBackgroundStyle.TONAL,
        parallaxEnabled = false,
        forceHighRefreshRate = false,
    ),
    HIGH(
        blurNavBar = false,
        blurRadius = 24f,
        homeBackgroundStyle = HomeBackgroundStyle.TONAL,
        parallaxEnabled = true,
        forceHighRefreshRate = true,
    ),
}

@Singleton
class DeviceGraphicsClassifier @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dataStore: DataStore<Preferences>,
) {
    fun resolveDeviceTier(): GraphicsPreset {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return GraphicsPreset.LOW
        }

        val activityManager =
            context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                ?: return GraphicsPreset.LOW

        if (activityManager.isLowRamDevice) {
            return GraphicsPreset.LOW
        }

        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)

        val totalMemInGb = memoryInfo.totalMem.toDouble() / (1024.0 * 1024.0 * 1024.0)

        return when {
            totalMemInGb < 4.5 -> GraphicsPreset.LOW
            totalMemInGb >= 7.5 -> GraphicsPreset.HIGH
            else -> GraphicsPreset.MEDIUM
        }
    }

    /**
     * One-time puro tuning migration for installs that already ran an older build.
     * Values still sitting at the old defaults are moved to the faster brand defaults;
     * anything the user explicitly changed away from those defaults is preserved.
     */
    suspend fun applyPuroTuningDefaultsIfNeeded() {
        dataStore.edit { preferences ->
            if (preferences[PuroTuningAppliedKey] == true) return@edit
            preferences[PuroTuningAppliedKey] = true

            if (preferences[DynamicThemeKey] == null || preferences[DynamicThemeKey] == true) {
                preferences[DynamicThemeKey] = false
            }
            if (preferences[CustomThemeColorKey] == null || preferences[CustomThemeColorKey] == "default") {
                preferences[CustomThemeColorKey] = PuroBrandThemeHex
            }
            if (preferences[DotMatrixAccentsKey] == null || preferences[DotMatrixAccentsKey] == true) {
                preferences[DotMatrixAccentsKey] = false
            }
            if (preferences[BlurNavBarKey] == null || preferences[BlurNavBarKey] == true) {
                preferences[BlurNavBarKey] = false
            }
            if (preferences[TransitionBlurKey] == null || preferences[TransitionBlurKey] == true) {
                preferences[TransitionBlurKey] = false
            }
            if (
                preferences[HomeBackgroundStyleKey] == null ||
                preferences[HomeBackgroundStyleKey] == HomeBackgroundStyle.PARTICLES.name
            ) {
                preferences[HomeBackgroundStyleKey] = HomeBackgroundStyle.TONAL.name
            }
        }
    }

    suspend fun applyDefaultPresetIfFirstRun() {
        dataStore.edit { preferences ->
            if (preferences[GraphicsPresetAppliedKey] == true) return@edit

            val preset = resolveDeviceTier()
            preferences[GraphicsPresetAppliedKey] = true
            preferences[BlurNavBarKey] = preset.blurNavBar
            preferences[BlurRadiusKey] = preset.blurRadius
            preferences[HomeBackgroundStyleKey] = preset.homeBackgroundStyle.name
            preferences[HomeBackgroundParallaxEnabledKey] = preset.parallaxEnabled
            preferences[ForceHighRefreshRateKey] = preset.forceHighRefreshRate
        }
    }
}
