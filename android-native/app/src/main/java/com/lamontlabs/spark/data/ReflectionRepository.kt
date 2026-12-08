package com.lamontlabs.spark.data

import com.lamontlabs.spark.media.PrivatePhotoStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.UUID

class ReflectionRepository(private val dao: ReflectionDao, private val photos: PrivatePhotoStore) {
    fun observeAll(): Flow<List<ReflectionEntity>> = dao.observeAll()

    fun observeByDate(date: LocalDate): Flow<List<ReflectionEntity>> =
        dao.observeByDate(date.toString())

    suspend fun create(
        kind: String,
        body: String,
        date: LocalDate,
        mood: String? = null,
        photoId: String? = null,
        promptId: String? = null,
        nowUtcMillis: Long = System.currentTimeMillis()
    ): String = withPhotoAccess {
        require(photoId == null || photos.fileFor(photoId) != null) { "Missing attached photo" }
        val id = UUID.randomUUID().toString()
        dao.insert(
            ReflectionEntity(
                id = id,
                kind = kind,
                body = body.trim(),
                reflectionDate = date.toString(),
                createdAtUtc = nowUtcMillis,
                updatedAtUtc = nowUtcMillis,
                mood = mood,
                photoId = photoId,
                promptId = promptId
            )
        )
        id
    }

    suspend fun findById(id: String): ReflectionEntity? = dao.findById(id)

    suspend fun update(
        original: ReflectionEntity,
        body: String,
        mood: String?,
        photoId: String?,
        nowUtcMillis: Long = System.currentTimeMillis()
    ): Boolean = withPhotoAccess {
        if (dao.findById(original.id) != original) return@withPhotoAccess false
        require(photoId == original.photoId || photoId == null || photos.fileFor(photoId) != null) {
            "Missing attached photo"
        }
        val updated = original.copy(
            body = body.trim(),
            mood = mood,
            photoId = photoId,
            updatedAtUtc = maxOf(nowUtcMillis, original.updatedAtUtc)
        )
        if (dao.update(updated) != 1) return@withPhotoAccess false
        if (photoId != original.photoId) original.photoId?.let { deleteUnreferencedPhoto(it) }
        true
    }

    suspend fun delete(original: ReflectionEntity): Boolean = withPhotoAccess {
        if (dao.findById(original.id) != original) return@withPhotoAccess false
        if (dao.deleteById(original.id) != 1) return@withPhotoAccess false
        original.photoId?.let { deleteUnreferencedPhoto(it) }
        true
    }

    suspend fun discardDraftPhoto(photoId: String) = withPhotoAccess {
        deleteUnreferencedPhoto(photoId)
    }

    private suspend fun deleteUnreferencedPhoto(photoId: String) {
        if (dao.countPhotoReferences(photoId) == 0) photos.delete(photoId)
    }

    private suspend fun <T> withPhotoAccess(action: suspend () -> T): T =
        withContext(Dispatchers.IO) {
            journalPhotoAccess.withLock {
                withContext(NonCancellable) { action() }
            }
        }
}
