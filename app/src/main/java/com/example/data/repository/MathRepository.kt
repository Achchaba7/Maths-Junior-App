package com.example.data.repository

import com.example.data.dao.MathDao
import com.example.data.entity.HistoryRecordEntity
import com.example.data.entity.UserProgressEntity
import com.example.model.AvatarItem
import com.example.model.BadgeItem
import com.example.model.OperationType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

class MathRepository(private val mathDao: MathDao) {

    val userProgress: Flow<UserProgressEntity> = mathDao.getUserProgress().map { entity ->
        entity ?: UserProgressEntity()
    }

    val historyRecords: Flow<List<HistoryRecordEntity>> = mathDao.getRecentHistory()

    val allBadges = listOf(
        BadgeItem("first_step", "Premier Pas", "Résous ta première opération !", "🌟", 1),
        BadgeItem("addition_star", "As de l'Addition", "Gagne 15 étoiles en addition", "➕", 15),
        BadgeItem("subtraction_star", "Roi de la Soustraction", "Gagne 15 étoiles en soustraction", "➖", 15),
        BadgeItem("multiplication_star", "Magicien des Tables", "Gagne 15 étoiles en multiplication", "✖️", 15),
        BadgeItem("streak_master", "Super Assidu", "Obtiens une série de 5 calculs sans faute", "🔥", 5),
        BadgeItem("speed_demon", "Éclair du Calcul", "Fais plus de 10 calculs justes en Défi Chrono", "⚡", 10),
        BadgeItem("hundred_club", "Club des 100", "Résous 100 opérations avec succès", "💯", 100),
        BadgeItem("grand_master", "Grand Génie des Maths", "Débloque le niveau 5 dans toutes les opérations", "👑", 5)
    )

    val allAvatars = listOf(
        AvatarItem("owl_mathi", "Mathi la Chouette", "Guide Sage", "🦉", 0, true, "Calculons ensemble avec joie !"),
        AvatarItem("fox_piko", "Piko le Renard", "Malin & Rapide", "🦊", 25, false, "Hop ! Une bonne réponse trouvée !"),
        AvatarItem("star_stella", "Stella l'Étoile", "Cosmique Brillante", "⭐", 60, false, "Vers l'infini et les mathématiques !"),
        AvatarItem("dragon_leon", "Léon le Dragon", "Gardien des Nombres", "🐲", 120, false, "Le feu sacré des calculs posés !"),
        AvatarItem("robot_bolt", "Bolt le Robot", "Calculateur Ultime", "🤖", 200, false, "Bip-boup ! Calcul parfait à 100% !")
    )

    suspend fun recordOperationResult(
        operationType: OperationType,
        levelNumber: Int,
        isCorrect: Boolean,
        starsEarned: Int
    ) {
        // Fetch or init progress
        // We will update in Room
    }

    suspend fun saveProgress(progress: UserProgressEntity) {
        mathDao.saveUserProgress(progress)
    }

    suspend fun addHistory(
        modeName: String,
        operationType: String,
        levelNumber: Int,
        score: Int,
        totalQuestions: Int,
        starsEarned: Int,
        durationSeconds: Int = 0
    ) {
        mathDao.insertHistoryRecord(
            HistoryRecordEntity(
                modeName = modeName,
                operationType = operationType,
                levelNumber = levelNumber,
                score = score,
                totalQuestions = totalQuestions,
                starsEarned = starsEarned,
                durationSeconds = durationSeconds
            )
        )
    }
}
