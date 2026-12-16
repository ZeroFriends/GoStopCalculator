package zero.friends.gostopcalculator.ui.ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class NativeAdSlotProviderRegistryTest {

    private class FakeNativeAdSlotProvider : NativeAdSlotProvider {
        @Composable
        override fun rememberSlotState(
            placement: GoStopAdPlacement,
            enabled: Boolean,
        ): GoStopNativeAdSlotState =
            EmptyGoStopNativeAdSlotState

        @Composable
        override fun RenderNativeAdContent(
            state: GoStopNativeAdSlotState,
            modifier: Modifier,
        ) = Unit
    }

    @BeforeTest
    fun setUp() {
        NativeAdSlotProviderRegistry.reset()
    }

    @AfterTest
    fun tearDown() {
        NativeAdSlotProviderRegistry.reset()
    }

    @Test
    fun `미등록 상태의 기본 current()는 null이고 EmptyGoStopNativeAdSlotState는 미로드 상태다`() {
        assertNull(NativeAdSlotProviderRegistry.current())
        assertFalse(EmptyGoStopNativeAdSlotState.isLoaded)
    }

    @Test
    fun `install 후 current()가 등록된 Provider를 반환하고 reset 후 null로 초기화된다`() {
        val provider = FakeNativeAdSlotProvider()
        NativeAdSlotProviderRegistry.install(provider)
        assertSame(provider, NativeAdSlotProviderRegistry.current())

        NativeAdSlotProviderRegistry.reset()
        assertNull(NativeAdSlotProviderRegistry.current())
    }

    @Test
    fun `GoStopAdPlacement의 모든 슬롯 키는 공백이 아니고 중복되지 않는다`() {
        val keys = GoStopAdPlacement.entries.map { it.slotKey }
        assertEquals(7, keys.size)
        assertTrue(keys.all { it.isNotBlank() })
        assertEquals(7, keys.toSet().size)
    }
}
