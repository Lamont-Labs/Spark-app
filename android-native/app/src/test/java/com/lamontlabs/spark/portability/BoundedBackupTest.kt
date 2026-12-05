package com.lamontlabs.spark.portability

import org.junit.Assert.assertEquals
import org.junit.Test

class BoundedBackupTest {
    @Test fun acceptsAnExactLimitAndPreservesUtf8() {
        val data = "léger".toByteArray(Charsets.UTF_8)
        assertEquals("léger", data.inputStream().readBackup(data.size))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsLargerInputRatherThanImportingAPrefix() {
        "abcd".byteInputStream().readBackup(3)
    }
}
