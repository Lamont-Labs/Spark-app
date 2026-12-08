package com.lamontlabs.spark.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReflectionDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(reflection: ReflectionEntity)

    @Transaction
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(reflections: List<ReflectionEntity>): List<Long>

    @Query("SELECT * FROM reflections ORDER BY reflection_date DESC, created_at_utc DESC, id DESC")
    suspend fun snapshotAll(): List<ReflectionEntity>

    @Query("SELECT * FROM reflections WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): ReflectionEntity?

    @Query("SELECT * FROM reflections ORDER BY reflection_date DESC, created_at_utc DESC, id DESC")
    fun observeAll(): Flow<List<ReflectionEntity>>

    @Query("SELECT * FROM reflections WHERE reflection_date = :date ORDER BY created_at_utc DESC, id DESC")
    fun observeByDate(date: String): Flow<List<ReflectionEntity>>

    @Query("DELETE FROM reflections WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Update
    suspend fun update(reflection: ReflectionEntity): Int

    @Query("SELECT COUNT(*) FROM reflections WHERE photo_id = :photoId")
    suspend fun countPhotoReferences(photoId: String): Int
}
