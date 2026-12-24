package com.darkxwn.labtrack.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DisciplineDao {

    @Query("SELECT * FROM disciplines ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<DisciplineEntity>>

    @Query("SELECT * FROM disciplines ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAll(): List<DisciplineEntity>

    @Query("SELECT * FROM disciplines WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): DisciplineEntity?

    @Query("SELECT * FROM disciplines WHERE uid = :uid LIMIT 1")
    suspend fun getByUid(uid: String): DisciplineEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: DisciplineEntity): Long

    @Update
    suspend fun update(entity: DisciplineEntity)

    @Query("DELETE FROM disciplines WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM disciplines")
    suspend fun deleteAll()
}

@Dao
interface WorkItemDao {

    @Query("SELECT * FROM works ORDER BY disciplineId ASC, orderIndex ASC, id ASC")
    fun observeAll(): Flow<List<WorkItemEntity>>

    @Query("SELECT * FROM works ORDER BY disciplineId ASC, orderIndex ASC, id ASC")
    suspend fun getAll(): List<WorkItemEntity>

    @Query("SELECT * FROM works WHERE disciplineId = :disciplineId ORDER BY orderIndex ASC, id ASC")
    suspend fun getByDisciplineId(disciplineId: Long): List<WorkItemEntity>

    @Query("SELECT * FROM works WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): WorkItemEntity?

    @Query("SELECT * FROM works WHERE uid = :uid LIMIT 1")
    suspend fun getByUid(uid: String): WorkItemEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: WorkItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(entities: List<WorkItemEntity>)

    @Update
    suspend fun update(entity: WorkItemEntity)

    @Query("UPDATE works SET status = :status, updatedAtEpochMillis = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, updatedAt: Long)

    @Query("DELETE FROM works WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM works WHERE disciplineId = :disciplineId")
    suspend fun deleteByDisciplineId(disciplineId: Long)

    @Query("DELETE FROM works")
    suspend fun deleteAll()
}
