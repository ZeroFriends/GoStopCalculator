package zero.friends.domain.usecase.round

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import zero.friends.domain.model.Gamer
import zero.friends.domain.model.Round
import zero.friends.domain.model.ScoreOption
import zero.friends.domain.model.Target
import zero.friends.domain.model.WinnerOption

class NagariStateResolverTest {

    private fun round(
        id: Long,
        gameId: Long = 1L,
        isNagari: Boolean = false,
        nagariStreak: Int = 0,
    ) = Round(
        id = id,
        gameId = gameId,
        isNagari = isNagari,
        nagariStreak = nagariStreak,
    )

    private fun gamer(
        roundId: Long,
        id: Long = roundId * 10,
        account: Int = 0,
        winnerOption: WinnerOption? = null,
        scoreOption: List<ScoreOption> = emptyList(),
        calculate: List<Target> = emptyList(),
    ) = Gamer(
        id = id,
        roundId = roundId,
        name = "P$id",
        account = account,
        winnerOption = winnerOption,
        scoreOption = scoreOption,
        calculate = calculate,
    )

    @Test
    fun `isCompletedRound는 빈 게이머 목록을 제외하고 나가리·승자·삼연뻑·정산 존재 여부만 완료로 판정한다`() {
        assertFalse(round(id = 1L, isNagari = true).isCompletedRound(emptyList()))
        assertTrue(round(id = 1L, isNagari = true).isCompletedRound(listOf(gamer(1L))))
        assertTrue(round(id = 2L).isCompletedRound(listOf(gamer(2L, winnerOption = WinnerOption.Winner))))
        assertTrue(round(id = 3L).isCompletedRound(listOf(gamer(3L, scoreOption = listOf(ScoreOption.ThreeFuck)))))
        assertTrue(round(id = 4L).isCompletedRound(listOf(gamer(4L, account = 100))))
        assertTrue(round(id = 5L).isCompletedRound(listOf(gamer(5L, calculate = listOf(Target(2L, "B", 100))))))
        assertFalse(round(id = 6L).isCompletedRound(listOf(gamer(6L, scoreOption = listOf(ScoreOption.FirstFuck)))))
    }

    @Test
    fun `비정렬 라운드와 빈 준비 라운드 및 excludeRoundId가 있어도 최신 완료 라운드와 연속 횟수를 정확히 구한다`() {
        val rounds = listOf(
            round(id = 40L, isNagari = false), // 진행 중 빈 준비 라운드
            round(id = 20L, isNagari = true, nagariStreak = 2),
            round(id = 10L, isNagari = true, nagariStreak = 1),
            round(id = 30L, isNagari = true, nagariStreak = 3),
        )
        val gamersByRoundId = mapOf(
            10L to listOf(gamer(10L)),
            20L to listOf(gamer(20L)),
            30L to listOf(gamer(30L)),
            40L to listOf(gamer(40L)),
        )

        assertEquals(30L, resolveLatestCompletedRound(rounds, gamersByRoundId)?.id)
        assertEquals(3, resolveActiveNagariStreak(rounds, gamersByRoundId))
        assertEquals(3, resolveLatestActiveNagariRound(rounds, gamersByRoundId)?.nagariStreak)

        // R30 진입 시(excludeRoundId = 30L) 직전 완료 기준은 20L (2연속)
        assertEquals(20L, resolveLatestCompletedRound(rounds, gamersByRoundId, excludeRoundId = 30L)?.id)
        assertEquals(2, resolveActiveNagariStreak(rounds, gamersByRoundId, excludeRoundId = 30L))
    }

    @Test
    fun `중간 또는 이전 라운드 삭제 시 남은 이력 기준으로 연속 횟수가 재계산된다`() {
        // R1(나가리) + R2(나가리) 상태에서 R1 삭제 -> R2만 남아도 실연속 1 반환
        val afterDeleteR1 = listOf(
            round(id = 2L, isNagari = true, nagariStreak = 2),
        )
        val gamers = mapOf(
            1L to listOf(gamer(1L)),
            2L to listOf(gamer(2L)),
            3L to listOf(gamer(3L)),
        )
        assertEquals(1, resolveActiveNagariStreak(afterDeleteR1, gamers))
        assertEquals(1, resolveLatestActiveNagariRound(afterDeleteR1, gamers)?.nagariStreak)

        // R1(나가리) + R2(일반 승) + R3(나가리)에서 R2 삭제 -> R1, R3가 이어져 2연속으로 재산정
        val afterDeleteMiddleWin = listOf(
            round(id = 1L, isNagari = true, nagariStreak = 1),
            round(id = 3L, isNagari = true, nagariStreak = 1),
        )
        assertEquals(2, resolveActiveNagariStreak(afterDeleteMiddleWin, gamers))
        assertEquals(mapOf(1L to 1, 3L to 2), resolveEffectiveNagariStreaks(afterDeleteMiddleWin, gamers))
    }

    @Test
    fun `명시적 배수 해제(nagariStreak=0)는 이력을 끊고 이후 재나가리는 1부터 다시 누적한다`() {
        val rounds = listOf(
            round(id = 1L, isNagari = true, nagariStreak = 1),
            round(id = 2L, isNagari = true, nagariStreak = 0), // 상단 ⋮에서 배수 해제
            round(id = 3L, isNagari = true, nagariStreak = 1),
        )
        val gamers = mapOf(
            1L to listOf(gamer(1L)),
            2L to listOf(gamer(2L)),
            3L to listOf(gamer(3L)),
        )

        assertEquals(1, resolveActiveNagariStreak(rounds, gamers))
        assertEquals(1, resolveLatestActiveNagariRound(rounds, gamers)?.nagariStreak)

        // 아직 R3가 없을 때는 R2에서 해제되어 0 및 null 반환
        val onlyCleared = rounds.take(2)
        assertEquals(0, resolveActiveNagariStreak(onlyCleared, gamers))
        assertNull(resolveLatestActiveNagariRound(onlyCleared, gamers))
    }
}
