package zero.friends.gostopcalculator.ads

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import zero.friends.gostopcalculator.ui.ads.GoStopAdPlacement

class NativeAdEligibilityTest {

    @Test
    fun `DEBUG 빌드에서 디버그 광고 토글이 꺼져 있으면 null을 반환한다`() {
        assertNull(
            resolveEffectiveNativeAdUnitId(
                isDebugBuild = true,
                isDebugAdEnabled = false,
                configuredAdUnitId = GOOGLE_TEST_NATIVE_AD_UNIT_ID,
            )
        )
    }

    @Test
    fun `DEBUG 빌드에서 디버그 광고 토글이 켜져 있고 설정값이 있으면 해당 값을 반환한다`() {
        assertEquals(
            "ca-app-pub-3940256099942544/1044960115",
            resolveEffectiveNativeAdUnitId(
                isDebugBuild = true,
                isDebugAdEnabled = true,
                configuredAdUnitId = "  ca-app-pub-3940256099942544/1044960115  ",
            )
        )
    }

    @Test
    fun `DEBUG 빌드에서 디버그 광고 토글이 켜져 있고 설정값이 비어 있으면 공식 테스트 네이티브 ID를 반환한다`() {
        assertEquals(
            GOOGLE_TEST_NATIVE_AD_UNIT_ID,
            resolveEffectiveNativeAdUnitId(
                isDebugBuild = true,
                isDebugAdEnabled = true,
                configuredAdUnitId = "   ",
            )
        )
    }

    @Test
    fun `RELEASE 빌드에서 설정값이 비어 있거나 공백이면 null을 반환한다`() {
        assertNull(
            resolveEffectiveNativeAdUnitId(
                isDebugBuild = false,
                isDebugAdEnabled = true,
                configuredAdUnitId = "",
            )
        )
        assertNull(
            resolveEffectiveNativeAdUnitId(
                isDebugBuild = false,
                isDebugAdEnabled = false,
                configuredAdUnitId = "   ",
            )
        )
    }

    @Test
    fun `RELEASE 빌드에서 Google 공식 테스트 ID가 설정되어 있으면 차단을 위해 null을 반환한다`() {
        assertNull(
            resolveEffectiveNativeAdUnitId(
                isDebugBuild = false,
                isDebugAdEnabled = false,
                configuredAdUnitId = GOOGLE_TEST_NATIVE_AD_UNIT_ID,
            )
        )
        assertNull(
            resolveEffectiveNativeAdUnitId(
                isDebugBuild = false,
                isDebugAdEnabled = false,
                configuredAdUnitId = GOOGLE_TEST_NATIVE_AD_UNIT_ID.uppercase(),
            )
        )
    }

    @Test
    fun `RELEASE 빌드에서 운영 네이티브 ID가 설정되어 있으면 공백 제거 후 그대로 반환한다`() {
        assertEquals(
            "ca-app-pub-4169469417741632/9999999999",
            resolveEffectiveNativeAdUnitId(
                isDebugBuild = false,
                isDebugAdEnabled = false,
                configuredAdUnitId = " ca-app-pub-4169469417741632/9999999999 ",
            )
        )
    }

    @Test
    fun `모든 GoStopAdPlacement에 대해 설정된 광고 단위 ID가 비어 있지 않고 디버그 토글에 따라 해석된다`() {
        GoStopAdPlacement.entries.forEach { placement ->
            val configured = configuredNativeAdUnitId(placement)
            assertTrue(configured.isNotBlank())
            assertEquals(
                configured,
                resolveEffectiveNativeAdUnitId(
                    isDebugBuild = true,
                    isDebugAdEnabled = true,
                    configuredAdUnitId = configured,
                ),
            )
            assertNull(
                resolveEffectiveNativeAdUnitId(
                    isDebugBuild = true,
                    isDebugAdEnabled = false,
                    configuredAdUnitId = configured,
                ),
            )
        }
    }
}
