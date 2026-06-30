package com.cleanmax.feature.squeezer

data class SqueezeResult(
    val path: String,
    val originalBytes: Long,
    val finalBytes: Long,
    val replaced: Boolean,
    val message: String
) {
    val savedBytes: Long = (originalBytes - finalBytes).coerceAtLeast(0L)
}
