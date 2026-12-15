package zero.friends.data.repository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.ExperimentalResourceApi
import zero.friends.data.entity.RuleEntity
import zero.friends.data.entity.RuleEntity.Companion.toRule
import zero.friends.data.source.dao.RuleDao
import zero.friends.domain.model.Rule
import zero.friends.domain.repository.RuleRepository
import zero.friends.domain.util.Const
import zero.friends.domain.util.Inject
import zero.friends.gostopcalculator.shared.generated.resources.Res

private val ruleJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
}

internal fun defaultRulesFallback(): List<Rule> = listOf(
    Rule(name = Const.Rule.Score, isEssential = true, script = "필수 항목입니다."),
    Rule(name = Const.Rule.Fuck, isEssential = false, script = ""),
    Rule(name = Const.Rule.FirstDdadak, isEssential = false, script = ""),
    Rule(name = Const.Rule.Sell, isEssential = false, script = "4인 플레이 시에만 적용됩니다."),
)

class RuleRepositoryImpl @Inject constructor(
    private val ruleDao: RuleDao,
) : RuleRepository {
    @OptIn(ExperimentalResourceApi::class)
    override suspend fun getDefaultRule(): List<Rule> = withContext(Dispatchers.Default) {
        try {
            val raw = Res.readBytes("files/rule.json").decodeToString()
            ruleJson.decodeFromString<List<Rule>>(raw).ifEmpty { defaultRulesFallback() }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            defaultRulesFallback()
        }
    }

    override suspend fun addNewRule(gameId: Long, rules: List<Rule>) {
        val entity = RuleEntity(
            rules = rules,
            gameId = gameId
        )
        ruleDao.insert(entity)
    }

    override suspend fun getRules(gameId: Long): List<Rule> {
        return withContext(Dispatchers.Default) {
            ruleDao.getRule(gameId).toRule()
        }
    }
}
