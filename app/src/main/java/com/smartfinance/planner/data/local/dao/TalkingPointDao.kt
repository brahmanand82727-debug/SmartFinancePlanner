package com.smartfinance.planner.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.smartfinance.planner.data.local.entity.TalkingPointEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TalkingPointDao {
    @Query("SELECT * FROM talking_points WHERE personId = :personId ORDER BY createdAt ASC")
    fun observeByPerson(personId: Long): Flow<List<TalkingPointEntity>>

    // Filtered by category. "All" returns every point for the person.
    @Query("SELECT * FROM talking_points WHERE personId = :personId AND (:category = 'All' OR category = :category) ORDER BY createdAt ASC")
    fun observeByPersonAndCategory(personId: Long, category: String): Flow<List<TalkingPointEntity>>

    @Query("SELECT * FROM talking_points WHERE id = :id")
    suspend fun getById(id: Long): TalkingPointEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(point: TalkingPointEntity): Long

    @Update
    suspend fun update(point: TalkingPointEntity)

    @Delete
    suspend fun delete(point: TalkingPointEntity)

    @Query("DELETE FROM talking_points WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM talking_points WHERE personId = :personId")
    suspend fun deleteByPerson(personId: Long)

    // Pending (not yet discussed) count per person.
    @Query("SELECT COUNT(*) FROM talking_points WHERE personId = :personId AND isDiscussed = 0")
    suspend fun pendingCount(personId: Long): Int

    // Reactive pending count per person (used by PeopleList badges).
    @Query("SELECT personId AS personId, COUNT(*) AS pending FROM talking_points WHERE isDiscussed = 0 GROUP BY personId")
    fun observePendingCounts(): Flow<List<PendingCountRow>>

    data class PendingCountRow(val personId: Long, val pending: Int)
}