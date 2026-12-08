package com.lamontlabs.spark.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lamontlabs.spark.media.PrivatePhotoStore
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReflectionRepositoryInstrumentedTest {
    private lateinit var db: SparkDatabase
    private lateinit var repository: ReflectionRepository
    private lateinit var photos: PrivatePhotoStore
    private val testPhotos = mutableListOf<String>()
    private val date = LocalDate.of(2026, 12, 7)

    @Before fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, SparkDatabase::class.java).build()
        photos = PrivatePhotoStore(context)
        repository = ReflectionRepository(db.reflectionDao(), photos)
    }

    @After fun cleanup() {
        db.close()
        testPhotos.forEach { photos.delete(it) }
    }

    @Test fun editsPreserveMetadataAndRejectStaleWrites() = runBlocking {
        val id = repository.create("WIN", "I tried something new.", date, mood = "Proud",
            promptId = "win-shared-001", nowUtcMillis = 100L)
        val original = requireNotNull(repository.findById(id))

        assertTrue(repository.update(original, "  I made time to try.  ", "Calm", null, nowUtcMillis = 500L))
        val edited = requireNotNull(repository.findById(id))
        assertEquals(original.copy(body = "I made time to try.", mood = "Calm", updatedAtUtc = 500L), edited)
        assertFalse(repository.update(original, "An older draft", "Hopeful", null))
        assertFalse(repository.delete(original))
        assertEquals(edited, repository.findById(id))
        assertTrue(repository.delete(edited))
        assertNull(repository.findById(id))
    }

    @Test fun photoCleanupPreservesSharedAndCommittedAttachments() = runBlocking {
        val shared = newAttachment()
        val replacement = newAttachment()
        val firstId = repository.create("GRATITUDE", "", date, photoId = shared)
        val secondId = repository.create("WIN", "Good company", date, photoId = shared)
        val first = requireNotNull(repository.findById(firstId))
        val second = requireNotNull(repository.findById(secondId))

        assertTrue(repository.update(first, "", null, replacement))
        repository.discardDraftPhoto(replacement)
        assertNotNull(photos.fileFor(replacement))
        assertNotNull(photos.fileFor(shared))
        assertTrue(repository.delete(second))
        assertNull(photos.fileFor(shared))
        assertNotNull(photos.fileFor(replacement))
        assertTrue(repository.delete(requireNotNull(repository.findById(firstId))))
        assertNull(photos.fileFor(replacement))
    }

    private fun newAttachment(): String = UUID.randomUUID().toString().also { id ->
        testPhotos.add(id)
        photos.newPhotoFile(id).writeBytes(byteArrayOf(1, 2, 3))
    }
}
