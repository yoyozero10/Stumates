package com.aistudyloop.application.port

import com.aistudyloop.domain.model.StudyAttachment

/** Reads study material the learner picked on the device. */
interface AttachmentReader {
    /** [location] is the platform's address of the file (a content URI on Android). */
    suspend fun read(location: String): StudyAttachment
}
