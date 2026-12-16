package zero.friends.gostopcalculator

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetWorkCheckerTest {

    @Test
    fun `현재 활성 네트워크가 끊기면 fallback 조회 없이 false를 반환한다`() {
        var fallbackCalled = false
        val connected = resolveConnectedAfterLoss(
            activeNetwork = "wifi-1",
            lostNetwork = "wifi-1",
            fallbackCheck = {
                fallbackCalled = true
                true
            },
        )
        assertFalse(connected)
        assertFalse(fallbackCalled)
    }

    @Test
    fun `비활성 네트워크가 끊기면 현재 연결 상태를 재조회한다`() {
        val connected = resolveConnectedAfterLoss(
            activeNetwork = "wifi-2",
            lostNetwork = "cellular-1",
            fallbackCheck = { true },
        )
        assertTrue(connected)
    }

    @Test
    fun `활성 네트워크의 capabilities 변경은 검증된 인터넷 여부를 그대로 반영한다`() {
        var fallbackCalled = false
        val validated = resolveConnectedFromCapabilities(
            activeNetwork = "wifi-1",
            changedNetwork = "wifi-1",
            isValidatedInternet = true,
            fallbackCheck = {
                fallbackCalled = true
                false
            },
        )
        assertTrue(validated)
        assertFalse(fallbackCalled)

        val unvalidated = resolveConnectedFromCapabilities(
            activeNetwork = "wifi-1",
            changedNetwork = "wifi-1",
            isValidatedInternet = false,
            fallbackCheck = { true },
        )
        assertFalse(unvalidated)
    }

    @Test
    fun `다른 네트워크의 capabilities 변경은 현재 활성 네트워크 상태를 재조회한다`() {
        val connected = resolveConnectedFromCapabilities(
            activeNetwork = "wifi-1",
            changedNetwork = "cellular-2",
            isValidatedInternet = false,
            fallbackCheck = { true },
        )
        assertTrue(connected)
    }
}
