package com.example.util

import com.example.model.DifficultyLevel
import com.example.model.OperationType
import com.example.model.VerticalProblem
import java.util.UUID
import kotlin.random.Random

object MathProblemGenerator {

    fun generateProblem(
        operationType: OperationType,
        level: DifficultyLevel
    ): VerticalProblem {
        val id = UUID.randomUUID().toString()
        return when (operationType) {
            OperationType.ADDITION -> generateAddition(id, level)
            OperationType.SUBTRACTION -> generateSubtraction(id, level)
            OperationType.MULTIPLICATION -> generateMultiplication(id, level)
        }
    }

    private fun generateAddition(id: String, level: DifficultyLevel): VerticalProblem {
        var top: Long
        var bottom: Long
        var hasCarrying = false
        var hint = ""

        when (level) {
            DifficultyLevel.LEVEL_1 -> {
                // CP/CE1: No carrying, single digit or up to 20
                val unitTop = Random.nextInt(1, 9)
                val unitBottom = Random.nextInt(1, 9 - unitTop + 1)
                val ten = if (Random.nextBoolean()) 10 else 0
                top = (ten + unitTop).toLong()
                bottom = unitBottom.toLong()
                hint = "Additionne d'abord les unités (à droite), puis les dizaines."
            }
            DifficultyLevel.LEVEL_2 -> {
                // CE1/CE2: 2 digits + 1-2 digits, carrying possible
                top = Random.nextInt(15, 89).toLong()
                bottom = Random.nextInt(5, 50).toLong()
                val topUnits = (top % 10).toInt()
                val botUnits = (bottom % 10).toInt()
                hasCarrying = (topUnits + botUnits) >= 10
                hint = if (hasCarrying) "Attention à la retenue au-dessus de la colonne des dizaines !" else "Additionne colonne par colonne en commençant par la droite."
            }
            DifficultyLevel.LEVEL_3 -> {
                // CE2/CM1: 3 digits + 2-3 digits
                top = Random.nextInt(120, 850).toLong()
                bottom = Random.nextInt(45, 500).toLong()
                hasCarrying = true
                hint = "N'oublie pas d'écrire tes retenues en haut si la somme dépasse 9 !"
            }
            DifficultyLevel.LEVEL_4 -> {
                // CM1/CM2: 3 to 4 digits
                top = Random.nextInt(350, 4500).toLong()
                bottom = Random.nextInt(150, 3500).toLong()
                hasCarrying = true
                hint = "Calcule soigneusement de droite à gauche : unités, dizaines, centaines..."
            }
            DifficultyLevel.LEVEL_5 -> {
                // CM2 Expert: 4 digits
                top = Random.nextInt(1500, 8900).toLong()
                bottom = Random.nextInt(850, 7500).toLong()
                hasCarrying = true
                hint = "Défi expert : additionne les milliers, centaines, dizaines et unités !"
            }
        }

        val expected = top + bottom
        val digitsCount = maxOf(top.toString().length, bottom.toString().length, expected.toString().length)

        return VerticalProblem(
            id = id,
            topNumber = top,
            bottomNumber = bottom,
            operation = OperationType.ADDITION,
            expectedResult = expected,
            hasCarrying = hasCarrying,
            columnDigits = digitsCount,
            hint = hint
        )
    }

    private fun generateSubtraction(id: String, level: DifficultyLevel): VerticalProblem {
        var top: Long
        var bottom: Long
        var hasBorrow = false
        var hint = ""

        when (level) {
            DifficultyLevel.LEVEL_1 -> {
                // CP/CE1: No borrow, small numbers
                top = Random.nextInt(6, 19).toLong()
                val topUnit = (top % 10).toInt()
                val botUnit = if (topUnit > 0) Random.nextInt(1, topUnit + 1) else 0
                bottom = if (botUnit == 0) Random.nextInt(1, 6).toLong() else botUnit.toLong()
                if (bottom > top) {
                    val t = top; top = bottom; bottom = t
                }
                hint = "Retire le nombre du bas au nombre du haut pour chaque colonne."
            }
            DifficultyLevel.LEVEL_2 -> {
                // CE1/CE2: 2 digits
                val t = Random.nextInt(25, 95)
                val b = Random.nextInt(10, t)
                top = t.toLong()
                bottom = b.toLong()
                hasBorrow = (top % 10) < (bottom % 10)
                hint = if (hasBorrow) "Le chiffre du haut est plus petit que celui du bas : pense à l'emprunt/retenue !" else "Soustrait les unités, puis les dizaines."
            }
            DifficultyLevel.LEVEL_3 -> {
                // CE2/CM1: 3 digits
                top = Random.nextInt(200, 950).toLong()
                bottom = Random.nextInt(35, (top - 20).toInt()).toLong()
                hasBorrow = true
                hint = "Prends ton temps pour les retenues dans chaque colonne !"
            }
            DifficultyLevel.LEVEL_4 -> {
                // CM1/CM2: 3 to 4 digits with borrows
                top = Random.nextInt(1000, 5000).toLong()
                bottom = Random.nextInt(150, (top - 100).toInt()).toLong()
                hasBorrow = true
                hint = "Attention aux emprunts successifs si tu as des zéros au milieu !"
            }
            DifficultyLevel.LEVEL_5 -> {
                // CM2 Expert: 4 digits
                top = Random.nextInt(3000, 9999).toLong()
                bottom = Random.nextInt(800, (top - 500).toInt()).toLong()
                hasBorrow = true
                hint = "Grande soustraction posée : vérifie bien chaque étape !"
            }
        }

        val expected = top - bottom
        val digitsCount = maxOf(top.toString().length, bottom.toString().length)

        return VerticalProblem(
            id = id,
            topNumber = top,
            bottomNumber = bottom,
            operation = OperationType.SUBTRACTION,
            expectedResult = expected,
            hasCarrying = hasBorrow,
            columnDigits = digitsCount,
            hint = hint
        )
    }

    private fun generateMultiplication(id: String, level: DifficultyLevel): VerticalProblem {
        var top: Long
        var bottom: Long
        var hint = ""

        when (level) {
            DifficultyLevel.LEVEL_1 -> {
                // CP/CE1: Tables 2, 5, 10
                val multiplier = listOf(2, 5, 10).random()
                val multiplicand = Random.nextInt(1, 10)
                top = multiplicand.toLong()
                bottom = multiplier.toLong()
                hint = "Table de $multiplier : c'est $multiplier fois le nombre $top !"
            }
            DifficultyLevel.LEVEL_2 -> {
                // CE1/CE2: Tables 2 à 5, ou 2 chiffres × 1 chiffre simple
                val tables = listOf(2, 3, 4, 5).random()
                val multi = Random.nextInt(3, 15)
                top = multi.toLong()
                bottom = tables.toLong()
                hint = "Multiplie d'abord les unités par $bottom, puis les dizaines."
            }
            DifficultyLevel.LEVEL_3 -> {
                // CE2/CM1: 2 digits × 1 digit (tables 2 à 9)
                top = Random.nextInt(12, 85).toLong()
                bottom = Random.nextInt(3, 9).toLong()
                hint = "Calcule $bottom × les unités, note la retenue, puis $bottom × les dizaines + la retenue !"
            }
            DifficultyLevel.LEVEL_4 -> {
                // CM1/CM2: 3 digits × 1 digit ou 2 digits × 2 digits simples
                if (Random.nextBoolean()) {
                    top = Random.nextInt(110, 450).toLong()
                    bottom = Random.nextInt(4, 9).toLong()
                } else {
                    top = Random.nextInt(21, 65).toLong()
                    bottom = Random.nextInt(11, 25).toLong()
                }
                hint = "Multiplie chaque chiffre du haut par chaque chiffre du bas."
            }
            DifficultyLevel.LEVEL_5 -> {
                // CM2 Expert: 3 digits × 2 digits
                top = Random.nextInt(125, 750).toLong()
                bottom = Random.nextInt(12, 45).toLong()
                hint = "Défi expert : pose les lignes intermédiaires puis additionne-les !"
            }
        }

        val expected = top * bottom
        val digitsCount = maxOf(top.toString().length, bottom.toString().length, expected.toString().length)

        return VerticalProblem(
            id = id,
            topNumber = top,
            bottomNumber = bottom,
            operation = OperationType.MULTIPLICATION,
            expectedResult = expected,
            hasCarrying = true,
            columnDigits = digitsCount,
            hint = hint
        )
    }
}
