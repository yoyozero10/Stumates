package com.aistudyloop.domain.model

/** Optional study material imported from a file. */
sealed interface StudyAttachment {
    /** A PDF sent to the AI as base64, without a data-URL prefix. */
    data class Pdf(val base64: String, val sizeBytes: Int) : StudyAttachment

    /** A UTF-8 text file, merged into the request's material. */
    data class Text(val content: String) : StudyAttachment

    companion object {
        const val MAX_FILE_BYTES = 5_000_000
    }
}
