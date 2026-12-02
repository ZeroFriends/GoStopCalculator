package zero.friends.domain.usecase.calculate.integration

import kotlin.test.Test
import kotlin.test.assertEquals
import zero.friends.domain.model.Gamer
import zero.friends.domain.model.Target
import zero.friends.domain.usecase.calculate.AggregateGamerResultsUseCase

class AggregateGamerResultsUseCaseTest {

    private val aggregateGamerResultsUseCase = AggregateGamerResultsUseCase()

    @Test
    fun testAggregateSameGamerResultsAndTargets() {
        val gamer1Round1 = Gamer(
            id = 1,
            name = "PlayerA",
            account = 1000,
            calculate = listOf(
                Target(playerId = 2, name = "PlayerB", account = 1000)
            )
        )

        val gamer1Round2 = Gamer(
            id = 2,
            name = "PlayerA",
            account = 2000,
            calculate = listOf(
                Target(playerId = 2, name = "PlayerB", account = 1000),
                Target(playerId = 3, name = "PlayerC", account = 1000)
            )
        )

        val gamer2Round1 = Gamer(
            id = 3,
            name = "PlayerB",
            account = -1000,
            calculate = listOf(
                Target(playerId = 1, name = "PlayerA", account = -1000)
            )
        )

        val result = aggregateGamerResultsUseCase(listOf(gamer1Round1, gamer1Round2, gamer2Round1))

        assertEquals(2, result.size)

        val playerA = result.first { it.name == "PlayerA" }
        assertEquals(3000, playerA.account)
        assertEquals(2, playerA.calculate.size)

        val playerATargetB = playerA.calculate.first { it.name == "PlayerB" }
        assertEquals(2000, playerATargetB.account)

        val playerATargetC = playerA.calculate.first { it.name == "PlayerC" }
        assertEquals(1000, playerATargetC.account)
    }

    @Test
    fun testDifferentPlayersWithSameNameAreNotMerged() {
        val gamerA = Gamer(
            id = 1,
            playerId = 10,
            name = "Player",
            account = 1400,
            calculate = listOf(
                Target(playerId = 11, name = "Player", account = 700),
                Target(playerId = 12, name = "Player", account = 700)
            )
        )
        val gamerB = Gamer(id = 2, playerId = 11, name = "Player", account = -700)
        val gamerC = Gamer(id = 3, playerId = 12, name = "Player", account = -700)

        val result = aggregateGamerResultsUseCase(listOf(gamerA, gamerB, gamerC))

        assertEquals(3, result.size)
        val winner = result.first { it.playerId == 10L }
        assertEquals(1400, winner.account)
        assertEquals(2, winner.calculate.size)
        assertEquals(-700, result.first { it.playerId == 11L }.account)
        assertEquals(-700, result.first { it.playerId == 12L }.account)
    }

    @Test
    fun testLegacyTargetsWithRoundLocalIdsAggregateByName() {
        val round1Alice = Gamer(
            id = 101,
            playerId = 10,
            name = "Alice",
            account = 500,
            calculate = listOf(Target(playerId = 102, name = "Bob", account = 500))
        )
        val round1Bob = Gamer(id = 102, playerId = 20, name = "Bob", account = -500)
        // Simulate legacy Target.playerId colliding numerically with another player's Player.id (10)
        val round2Alice = Gamer(
            id = 201,
            playerId = 10,
            name = "Alice",
            account = 300,
            calculate = listOf(Target(playerId = 10, name = "Bob", account = 300))
        )
        val round2Bob = Gamer(id = 202, playerId = 20, name = "Bob", account = -300)

        val result = aggregateGamerResultsUseCase(listOf(round1Alice, round1Bob, round2Alice, round2Bob))

        assertEquals(2, result.size)
        val alice = result.first { it.playerId == 10L }
        assertEquals(800, alice.account)
        assertEquals(1, alice.calculate.size)
        assertEquals("Bob", alice.calculate.single().name)
        assertEquals(800, alice.calculate.single().account)
    }

    @Test
    fun testMixedLegacyAndNewTargetsForSamePlayerMergeIntoSingleRow() {
        // Round 1 (pre-v1.4.1): Target.playerId stored round-local Gamer.id (102)
        val round1Alice = Gamer(
            id = 101,
            playerId = 10,
            name = "Alice",
            account = 500,
            calculate = listOf(Target(playerId = 102, name = "Bob", account = 500))
        )
        val round1Bob = Gamer(id = 102, playerId = 20, name = "Bob", account = -500)

        // Round 2 (post-v1.4.1): Target.playerId stores persistent Player.id (20)
        val round2Alice = Gamer(
            id = 201,
            playerId = 10,
            name = "Alice",
            account = 700,
            calculate = listOf(Target(playerId = 20, name = "Bob", account = 700))
        )
        val round2Bob = Gamer(id = 202, playerId = 20, name = "Bob", account = -700)

        val result = aggregateGamerResultsUseCase(listOf(round1Alice, round1Bob, round2Alice, round2Bob))

        assertEquals(2, result.size)
        val alice = result.first { it.playerId == 10L }
        assertEquals(1200, alice.account)
        assertEquals(1, alice.calculate.size)
        assertEquals(20L, alice.calculate.single().playerId)
        assertEquals("Bob", alice.calculate.single().name)
        assertEquals(1200, alice.calculate.single().account)
    }

    @Test
    fun testAggregatedResultsAndTargetsKeepCanonicalPlayerOrder() {
        // Round 1: P3 wins against P2
        val r1P3 = Gamer(
            id = 1,
            playerId = 30L,
            name = "플레이어 3",
            account = 1000,
            calculate = listOf(Target(playerId = 20L, name = "플레이어 2", account = 1000)),
        )
        val r1P2 = Gamer(
            id = 2,
            playerId = 20L,
            name = "플레이어 2",
            account = -1000,
            calculate = listOf(Target(playerId = 30L, name = "플레이어 3", account = -1000)),
        )

        // Round 2: P1 wins against P3 & P2
        val r2P1 = Gamer(
            id = 3,
            playerId = 10L,
            name = "플레이어 1",
            account = 2000,
            calculate = listOf(
                Target(playerId = 30L, name = "플레이어 3", account = 1000),
                Target(playerId = 20L, name = "플레이어 2", account = 1000),
            ),
        )
        val r2P2 = Gamer(
            id = 4,
            playerId = 20L,
            name = "플레이어 2",
            account = -1000,
            calculate = listOf(Target(playerId = 10L, name = "플레이어 1", account = -1000)),
        )
        val r2P3 = Gamer(
            id = 5,
            playerId = 30L,
            name = "플레이어 3",
            account = -1000,
            calculate = listOf(Target(playerId = 10L, name = "플레이어 1", account = -1000)),
        )

        val result = aggregateGamerResultsUseCase(listOf(r1P3, r1P2, r2P1, r2P2, r2P3))
        assertEquals(listOf(10L, 20L, 30L), result.map { it.playerId })
        assertEquals(listOf(20L, 30L), result.first { it.playerId == 10L }.calculate.map { it.playerId })
        assertEquals(listOf(10L, 30L), result.first { it.playerId == 20L }.calculate.map { it.playerId })
    }

    @Test
    fun testUnresolvedLegacyTargetsSortAfterResolvedPlayerIds() {
        val unresolvedTarget = Target(playerId = 1L, name = "UnknownLegacy", account = 200)
        val resolvedTarget = Target(playerId = 20L, name = "Bob", account = 500)
        val alice = Gamer(
            id = 100,
            playerId = 10L,
            name = "Alice",
            account = 700,
            calculate = listOf(unresolvedTarget, resolvedTarget),
        )
        val legacyPlayer = Gamer(id = 2, playerId = 0L, name = "LegacyZero", account = -200)
        val bob = Gamer(id = 3, playerId = 20L, name = "Bob", account = -500)

        val result = aggregateGamerResultsUseCase(listOf(legacyPlayer, bob, alice))
        assertEquals(listOf(10L, 20L, 0L), result.map { it.playerId })
        assertEquals(
            listOf("Bob", "UnknownLegacy"),
            result.first { it.playerId == 10L }.calculate.map { it.name },
        )
    }
}
