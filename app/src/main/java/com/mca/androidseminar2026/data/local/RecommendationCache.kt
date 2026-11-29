package com.mca.androidseminar2026.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.RoomDatabase
import androidx.room.Transaction
import com.mca.androidseminar2026.model.RecommendedCombination
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "recommendation_combinations")
data class RecommendationCombinationEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val description: String,
)

@Entity(
    tableName = "recommendation_items",
    foreignKeys = [
        ForeignKey(
            entity = RecommendationCombinationEntity::class,
            parentColumns = ["id"],
            childColumns = ["recommendationId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RecommendationItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recommendationId: Long,
    val menuId: Int,
    val quantity: Int,
)

@Entity(tableName = "recommendation_metadata")
data class RecommendationMetadataEntity(
    @PrimaryKey val id: Int = 1,
    val successTimestamp: Long,
)

data class RecommendationCombinationWithItems(
    @Embedded val combination: RecommendationCombinationEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "recommendationId"
    )
    val items: List<RecommendationItemEntity>
) {
    fun toDomainModel(): RecommendedCombination {
        val quantities = items.associate { it.menuId to it.quantity }
        return RecommendedCombination(
            id = combination.id,
            name = combination.name,
            description = combination.description,
            quantities = quantities
        )
    }
}

@Dao
abstract class RecommendationDao {
    @Transaction
    @Query("SELECT * FROM recommendation_combinations")
    abstract fun observeCombinations(): Flow<List<RecommendationCombinationWithItems>>

    @Query("SELECT successTimestamp FROM recommendation_metadata WHERE id = 1")
    abstract fun observeTimestamp(): Flow<Long?>

    @Query("DELETE FROM recommendation_combinations")
    abstract suspend fun clearCombinations()

    @Query("DELETE FROM recommendation_metadata")
    abstract suspend fun clearMetadata()

    @androidx.room.Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    abstract suspend fun insertCombinations(combinations: List<RecommendationCombinationEntity>)

    @androidx.room.Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    abstract suspend fun insertItems(items: List<RecommendationItemEntity>)

    @androidx.room.Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    abstract suspend fun insertMetadata(metadata: RecommendationMetadataEntity)

    /** 응답 전체 검증 후 추천 목록과 성공 시각을 하나의 트랜잭션으로 원자적 교체합니다. */
    @Transaction
    open suspend fun saveRecommendations(
        combinations: List<RecommendationCombinationEntity>,
        items: List<RecommendationItemEntity>,
        timestamp: Long
    ) {
        clearCombinations()
        clearMetadata()
        insertCombinations(combinations)
        insertItems(items)
        insertMetadata(RecommendationMetadataEntity(successTimestamp = timestamp))
    }
}

@Database(
    entities = [
        RecommendationCombinationEntity::class,
        RecommendationItemEntity::class,
        RecommendationMetadataEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RecommendationDatabase : RoomDatabase() {
    abstract fun recommendationDao(): RecommendationDao
}
