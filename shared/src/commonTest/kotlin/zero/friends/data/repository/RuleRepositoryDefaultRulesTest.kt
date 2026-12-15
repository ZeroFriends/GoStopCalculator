package zero.friends.data.repository

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import zero.friends.domain.util.Const

class RuleRepositoryDefaultRulesTest {

    @Test
    fun `기본 룰 폴백은 4개의 표준 규칙을 반환한다`() {
        val rules = defaultRulesFallback()
        assertEquals(
            listOf(
                Const.Rule.Score,
                Const.Rule.Fuck,
                Const.Rule.FirstDdadak,
                Const.Rule.Sell,
            ),
            rules.map { it.name },
        )
        assertTrue(rules.first { it.name == Const.Rule.Score }.isEssential)
    }
}
