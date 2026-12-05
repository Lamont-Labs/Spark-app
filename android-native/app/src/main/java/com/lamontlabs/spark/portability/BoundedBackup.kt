package com.lamontlabs.spark.portability

import java.io.ByteArrayOutputStream
import java.io.InputStream

/** Bounded legacy JSON read, using APIs available on every supported Android version. */
internal fun InputStream.readBackup(maxBytes: Int = 5_000_000): String {
    require(maxBytes > 0)
    val output = ByteArrayOutputStream(minOf(maxBytes, 8192))
    val buffer = ByteArray(8192)
    var remaining = maxBytes
    while (remaining > 0) {
        val read = read(buffer, 0, minOf(buffer.size, remaining))
        if (read < 0) return output.toString(Charsets.UTF_8.name())
        if (read == 0) {
            val byte = read()
            if (byte < 0) return output.toString(Charsets.UTF_8.name())
            output.write(byte)
            remaining--
        } else {
            output.write(buffer, 0, read)
            remaining -= read
        }
    }
    require(read() == -1) { "Backup exceeds 5 MB" }
    return output.toString(Charsets.UTF_8.name())
}
