package com.digivice.watch.data

enum class DigimonStage { BABY_1, BABY_2, CHILD, ADULT, PERFECT, ULTIMATE, MEGA_PLUS }
enum class AttributeType { NONE, VACCINE, VIRUS, DATA }

data class EvolutionReq(
    val targetId: String,
    val minSteps: Int,
    val minWins: Int,
    val minWinRate: Double,
    val requiresBossId: String?
)

data class DigimonForm(
    val id: String,
    val name: String,
    val stage: DigimonStage,
    val attribute: AttributeType,
    val hp: Int,
    val atk: Int,
    val spd: Int,
    val nextEvolutions: List<EvolutionReq>
)

data class DigimonLine(
    val lineId: String,
    val name: String,
    val starterId: String,
    val stages: List<DigimonForm>
)

data class EnemySpec(
    val id: String,
    val name: String,
    val attribute: AttributeType,
    val hp: Int,
    val atk: Int,
    val spd: Int
)

data class AreaStage(
    val areaId: String,
    val name: String,
    val targetSteps: Int,
    val encounters: List<EnemySpec>,
    val boss: EnemySpec
)

data class PlayerState(
    val currentDigimonId: String = "puttimon",
    val currentAreaIndex: Int = 0,
    val steps: Int = 0,
    val vitalPoints: Int = 100,
    val wins: Int = 0,
    val losses: Int = 0,
    val defeatedBossIds: Set<String> = emptySet()
) {
    val winRate: Double
        get() {
            val total = wins + losses
            return if (total == 0) 1.0 else wins.toDouble() / total.toDouble()
        }
}
