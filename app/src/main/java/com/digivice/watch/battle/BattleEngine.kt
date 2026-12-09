package com.digivice.watch.battle

import com.digivice.watch.data.AttributeType
import com.digivice.watch.data.DigimonForm
import com.digivice.watch.data.EnemySpec
import kotlin.math.max
import kotlin.random.Random

object BattleEngine {
    // Vaccine > Virus > Data > Vaccine
    fun advantageMultiplier(attacker: AttributeType, defender: AttributeType): Double {
        return when {
            attacker == AttributeType.VACCINE && defender == AttributeType.VIRUS -> 1.25
            attacker == AttributeType.VIRUS && defender == AttributeType.DATA -> 1.25
            attacker == AttributeType.DATA && defender == AttributeType.VACCINE -> 1.25
            defender == AttributeType.VACCINE && attacker == AttributeType.VIRUS -> 0.85
            defender == AttributeType.VIRUS && attacker == AttributeType.DATA -> 0.85
            defender == AttributeType.DATA && attacker == AttributeType.VACCINE -> 0.85
            else -> 1.0
        }
    }

    fun simulateAutoBattle(player: DigimonForm, enemy: EnemySpec, vitalPoints: Int): Boolean {
        var pHp = player.hp + (vitalPoints / 20)
        var eHp = enemy.hp
        val pMult = advantageMultiplier(player.attribute, enemy.attribute)
        val eMult = advantageMultiplier(enemy.attribute, player.attribute)

        var turn = 0
        while (pHp > 0 && eHp > 0 && turn < 40) {
            turn++
            if (player.spd >= enemy.spd) {
                val crit = if (Random.nextFloat() < 0.15f) 1.4 else 1.0
                eHp -= max(4, (player.atk * pMult * crit).toInt() - (enemy.spd / 6))
                if (eHp <= 0) break
                pHp -= max(3, (enemy.atk * eMult).toInt() - (player.spd / 6))
            } else {
                pHp -= max(3, (enemy.atk * eMult).toInt() - (player.spd / 6))
                if (pHp <= 0) break
                val crit = if (Random.nextFloat() < 0.15f) 1.4 else 1.0
                eHp -= max(4, (player.atk * pMult * crit).toInt() - (enemy.spd / 6))
            }
        }
        return pHp > 0
    }
}
