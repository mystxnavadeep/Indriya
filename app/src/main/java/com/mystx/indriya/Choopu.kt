package com.mystx.indriya

// Guidance only needs to know whether OCR text exists. Never retain a draft here.
enum class Choopu {
    Off, Pick, Review, Save;

    fun scanChanged(hasText: Boolean): Choopu = when {
        this == Off -> Off
        hasText -> Review
        else -> Pick
    }

    fun reviewed() = if (this == Review) Save else this

    companion object {
        fun start(hasText: Boolean) = Pick.scanChanged(hasText)
    }
}
