package zero.friends.domain.usecase.round

import zero.friends.domain.model.Gamer
import zero.friends.domain.model.Round
import zero.friends.domain.model.ScoreOption

/**
 * 라운드가 완료된 판(승자/삼연뻑/금전 정산 또는 나가리 선언)인지 판정한다.
 * 빈 준비 라운드(승자 없음 · 0원 · 나가리 아님)는 대기 나가리 연속 횟수를 끊지 않도록 제외한다.
 */
fun Round.isCompletedRound(gamers: List<Gamer>): Boolean {
    if (gamers.isEmpty()) return false
    if (isNagari) return true
    return gamers.any { gamer ->
        gamer.winnerOption != null ||
            ScoreOption.ThreeFuck in gamer.scoreOption ||
            gamer.account != 0 ||
            gamer.calculate.isNotEmpty()
    }
}

private fun List<Round>.sortedByIdIfNeeded(): List<Round> {
    if (size <= 1) return this
    for (i in 1 until size) {
        if (this[i - 1].id > this[i].id) {
            return sortedBy { it.id }
        }
    }
    return this
}

/**
 * 완료된 라운드 이력(id 오름차순)을 바탕으로 각 라운드 시점의 실제 유효 나가리 연속 횟수를 재계산한다.
 * (이전/중도 라운드 삭제 시에도 남은 이력과 명시적 배수 해제(`isNagari && nagariStreak <= 0`)를 반영한 SSOT)
 */
fun resolveEffectiveNagariStreaks(
    rounds: List<Round>,
    gamersByRoundId: Map<Long, List<Gamer>>,
    excludeRoundId: Long? = null,
): Map<Long, Int> {
    if (rounds.isEmpty()) return emptyMap()
    val ordered = rounds.sortedByIdIfNeeded()
    val streaks = LinkedHashMap<Long, Int>(ordered.size)
    var running = 0
    for (round in ordered) {
        if (round.id == excludeRoundId) continue
        val roundGamers = gamersByRoundId[round.id].orEmpty()
        if (!round.isCompletedRound(roundGamers)) continue
        if (!round.isNagari) {
            running = 0
        } else if (round.nagariStreak <= 0) {
            running = 0
            streaks[round.id] = 0
        } else {
            running += 1
            streaks[round.id] = running
        }
    }
    return streaks
}

fun resolveLatestCompletedRound(
    rounds: List<Round>,
    gamersByRoundId: Map<Long, List<Gamer>>,
    excludeRoundId: Long? = null,
): Round? {
    val ordered = rounds.sortedByIdIfNeeded()
    for (i in ordered.lastIndex downTo 0) {
        val round = ordered[i]
        if (round.id != excludeRoundId && round.isCompletedRound(gamersByRoundId[round.id].orEmpty())) {
            return round
        }
    }
    return null
}

fun resolveActiveNagariStreak(
    rounds: List<Round>,
    gamersByRoundId: Map<Long, List<Gamer>>,
    excludeRoundId: Long? = null,
): Int {
    val latest = resolveLatestCompletedRound(rounds, gamersByRoundId, excludeRoundId) ?: return 0
    if (!latest.isNagari) return 0
    val streaks = resolveEffectiveNagariStreaks(rounds, gamersByRoundId, excludeRoundId)
    return (streaks[latest.id] ?: 0).coerceAtLeast(0)
}

fun resolveLatestActiveNagariRound(
    rounds: List<Round>,
    gamersByRoundId: Map<Long, List<Gamer>>,
): Round? {
    val latest = resolveLatestCompletedRound(rounds, gamersByRoundId) ?: return null
    if (!latest.isNagari) return null
    val effectiveStreak = resolveEffectiveNagariStreaks(rounds, gamersByRoundId)[latest.id] ?: 0
    return if (effectiveStreak > 0) latest.copy(nagariStreak = effectiveStreak) else null
}
