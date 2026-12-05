package com.lamontlabs.spark.journal

import com.lamontlabs.spark.data.ReflectionEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class JournalQueryTest {
    private fun sample(id: String, kind: String, text: String, photo: String? = null) =
        ReflectionEntity(id, kind, text, "2026-12-05", 1L, 1L, photoId = photo)

    private val entries = listOf(
        sample("1", "GRATITUDE", "A quiet morning walk"),
        sample("2", "WIN", "Finished my morning run"),
        sample("3", "WIN", "", photo = "photo.jpg")
    )

    @Test fun matchesTextIgnoringCaseAndOuterSpace() {
        assertEquals(listOf("1", "2"), matchReflections(entries, " MoRNing ", "ALL").map { it.id })
    }

    @Test fun combinesCategoryAndTextFilters() {
        assertEquals(listOf("2"), matchReflections(entries, "morning", "WIN").map { it.id })
        assertEquals(emptyList<ReflectionEntity>(), matchReflections(entries, "evening", "ALL"))
    }

    @Test fun includesPhotoOnlyEntriesWhenNotSearchingForText() {
        assertEquals(listOf("2", "3"), matchReflections(entries, "  ", "WIN").map { it.id })
    }
}
