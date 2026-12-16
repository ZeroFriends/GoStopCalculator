package zero.friends.gostopcalculator.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidForceUpdateGatewayTest {

    @Test
    fun `parseMinVersionCode는 정상 정수와 공백 포함 숫자만 파싱하고 비정상 문자열은 0으로 안전 폴백한다`() {
        assertEquals(26L, parseMinVersionCode("26"))
        assertEquals(26L, parseMinVersionCode("  26 \n"))
        assertEquals(0L, parseMinVersionCode("-1"))
        assertEquals(0L, parseMinVersionCode(""))
        assertEquals(0L, parseMinVersionCode("1.6.3"))
        assertEquals(0L, parseMinVersionCode("26.0"))
        assertEquals(0L, parseMinVersionCode(null))
    }

    @Test
    fun `isAllowedPlayStoreUrl은 공식 Play Store 스킴과 호스트만 허용한다`() {
        assertTrue(isAllowedPlayStoreUrl("market://details?id=zero.friends.gostopcalculator"))
        assertTrue(isAllowedPlayStoreUrl("https://play.google.com/store/apps/details?id=zero.friends.gostopcalculator"))
        assertFalse(isAllowedPlayStoreUrl("http://play.google.com/store/apps/details?id=zero.friends.gostopcalculator"))
        assertFalse(isAllowedPlayStoreUrl("https://evil.example.com/phishing"))
        assertFalse(isAllowedPlayStoreUrl("javascript:alert(1)"))
        assertFalse(isAllowedPlayStoreUrl(""))
    }
}
