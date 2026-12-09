package com.digivice.watch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.digivice.watch.battle.BattleEngine
import com.digivice.watch.data.*
import com.digivice.watch.ui.DigiviceScreen
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val lines = loadDigimonLinesFromAssets()
        val areas = loadAreasFromAssets()
        val allForms = lines.flatMap { it.stages }.associateBy { it.id }

        setContent {
            var state by remember { mutableStateOf(PlayerState()) }

            val currentForm = allForms[state.currentDigimonId]
                ?: lines.first().stages.first()
            val currentArea = areas.getOrElse(state.currentAreaIndex) { areas.first() }

            val eligibleEvolutions = currentForm.nextEvolutions.filter { req ->
                state.steps >= req.minSteps &&
                    state.wins >= req.minWins &&
                    state.winRate >= req.minWinRate &&
                    (req.requiresBossId == null || state.defeatedBossIds.contains(req.requiresBossId))
            }

            DigiviceScreen(
                form = currentForm,
                state = state,
                canEvolve = eligibleEvolutions.isNotEmpty(),
                onEvolveClick = {
                    val target = eligibleEvolutions.firstOrNull()
                    if (target != null && allForms.containsKey(target.targetId)) {
                        state = state.copy(currentDigimonId = target.targetId)
                    }
                },
                onBattleClick = {
                    val enemy = currentArea.encounters.randomOrNull() ?: currentArea.boss
                    val won = BattleEngine.simulateAutoBattle(currentForm, enemy, state.vitalPoints)
                    state = if (won) {
                        state.copy(
                            wins = state.wins + 1,
                            steps = state.steps + Random.nextInt(80, 180),
                            vitalPoints = (state.vitalPoints + 15).coerceAtMost(999)
                        )
                    } else {
                        state.copy(
                            losses = state.losses + 1,
                            vitalPoints = (state.vitalPoints - 10).coerceAtLeast(0)
                        )
                    }
                },
                onBossClick = {
                    val boss = currentArea.boss
                    val won = BattleEngine.simulateAutoBattle(currentForm, boss, state.vitalPoints)
                    if (won) {
                        val nextAreaIdx = (state.currentAreaIndex + 1).coerceAtMost(areas.lastIndex)
                        state = state.copy(
                            wins = state.wins + 1,
                            currentAreaIndex = nextAreaIdx,
                            vitalPoints = (state.vitalPoints + 30).coerceAtMost(999),
                            defeatedBossIds = state.defeatedBossIds + boss.id
                        )
                    } else {
                        state = state.copy(
                            losses = state.losses + 1,
                            vitalPoints = (state.vitalPoints - 15).coerceAtLeast(0)
                        )
                    }
                }
            )
        }
    }

    private fun loadDigimonLinesFromAssets(): List<DigimonLine> {
        val jsonStr = assets.open("digimon_db.json").bufferedReader().use { it.readText() }
        val root = JSONObject(jsonStr)
        val linesArr = root.getJSONArray("lines")
        val result = mutableListOf<DigimonLine>()

        for (i in 0 until linesArr.length()) {
            val lineObj = linesArr.getJSONObject(i)
            val stagesArr = lineObj.getJSONArray("stages")
            val stages = mutableListOf<DigimonForm>()

            for (j in 0 until stagesArr.length()) {
                val sObj = stagesArr.getJSONObject(j)
                val nextArr = sObj.optJSONArray("nextEvolutions") ?: JSONArray()
                val nextList = mutableListOf<EvolutionReq>()

                for (k in 0 until nextArr.length()) {
                    val nObj = nextArr.getJSONObject(k)
                    nextList.add(
                        EvolutionReq(
                            targetId = nObj.getString("targetId"),
                            minSteps = nObj.optInt("minSteps", 0),
                            minWins = nObj.optInt("minWins", 0),
                            minWinRate = nObj.optDouble("minWinRate", 0.0),
                            requiresBossId = if (nObj.isNull("requiresBossId")) null else nObj.optString("requiresBossId")
                        )
                    )
                }

                stages.add(
                    DigimonForm(
                        id = sObj.getString("id"),
                        name = sObj.getString("name"),
                        stage = DigimonStage.valueOf(sObj.getString("stage")),
                        attribute = AttributeType.valueOf(sObj.getString("attribute")),
                        hp = sObj.getInt("hp"),
                        atk = sObj.getInt("atk"),
                        spd = sObj.getInt("spd"),
                        nextEvolutions = nextList
                    )
                )
            }

            result.add(
                DigimonLine(
                    lineId = lineObj.getString("lineId"),
                    name = lineObj.getString("name"),
                    starterId = lineObj.getString("starterId"),
                    stages = stages
                )
            )
        }
        return result
    }

    private fun loadAreasFromAssets(): List<AreaStage> {
        val jsonStr = assets.open("stages_db.json").bufferedReader().use { it.readText() }
        val root = JSONObject(jsonStr)
        val areasArr = root.getJSONArray("areas")
        val result = mutableListOf<AreaStage>()

        for (i in 0 until areasArr.length()) {
            val aObj = areasArr.getJSONObject(i)
            val encArr = aObj.getJSONArray("encounters")
            val encounters = mutableListOf<EnemySpec>()

            for (j in 0 until encArr.length()) {
                val eObj = encArr.getJSONObject(j)
                encounters.add(
                    EnemySpec(
                        id = eObj.getString("id"),
                        name = eObj.getString("name"),
                        attribute = AttributeType.valueOf(eObj.getString("attribute")),
                        hp = eObj.getInt("hp"),
                        atk = eObj.getInt("atk"),
                        spd = eObj.getInt("spd")
                    )
                )
            }

            val bObj = aObj.getJSONObject("boss")
            val boss = EnemySpec(
                id = bObj.getString("id"),
                name = bObj.getString("name"),
                attribute = AttributeType.valueOf(bObj.getString("attribute")),
                hp = bObj.getInt("hp"),
                atk = bObj.getInt("atk"),
                spd = bObj.getInt("spd")
            )

            result.add(
                AreaStage(
                    areaId = aObj.getString("areaId"),
                    name = aObj.getString("name"),
                    targetSteps = aObj.optInt("targetSteps", 1000),
                    encounters = encounters,
                    boss = boss
                )
            )
        }
        return result
    }
}
