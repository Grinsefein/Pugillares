package com.example.util

import java.security.SecureRandom
import java.util.UUID

/**
 * Generates RFC 9562 UUIDv7 identifiers (time-ordered 48-bit Unix epoch ms + randomness).
 * Compatible with Android API 24+ without experimental stdlib opt-ins.
 */
object UuidV7 {
    private val random = SecureRandom()

    fun generate(timestampMs: Long = System.currentTimeMillis()): String {
        val randomBytes = ByteArray(10)
        random.nextBytes(randomBytes)

        var msb = (timestampMs and 0xFFFFFFFFFFFFL) shl 16
        msb = msb or (0x7000L) // Version 7
        msb = msb or (((randomBytes[0].toLong() and 0x0FL) shl 8) or (randomBytes[1].toLong() and 0xFFL))

        var lsb = ((randomBytes[2].toLong() and 0x3FL) or 0x80L) shl 56 // Variant 10xx
        for (i in 3 until 10) {
            lsb = lsb or ((randomBytes[i].toLong() and 0xFFL) shl ((9 - i) * 8))
        }

        return UUID(msb, lsb).toString()
    }
}
