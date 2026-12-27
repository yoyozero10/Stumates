package com.aistudyloop.data.file

import android.content.ContentResolver
import android.net.Uri
import android.util.Base64
import com.aistudyloop.application.port.AttachmentReader
import com.aistudyloop.domain.model.StudyAttachment
import com.aistudyloop.domain.model.StudyAttachment.Companion.MAX_FILE_BYTES
import com.aistudyloop.domain.model.StudyPlanRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction

/** [AttachmentReader] over Android content URIs. Reads a user-picked PDF or UTF-8 text file into a [StudyAttachment], enforcing the size limits. */
class ContentAttachmentReader(private val resolver: ContentResolver) : AttachmentReader {
    override suspend fun read(location: String): StudyAttachment = withContext(Dispatchers.IO) {
        val uri = Uri.parse(location)
        val bytes = readBounded(uri)
        val isPdf = bytes.take(PDF_MAGIC.size).toByteArray().contentEquals(PDF_MAGIC)
        require(resolver.getType(uri) != "application/pdf" || isPdf) { "Not a PDF" }
        if (isPdf) StudyAttachment.Pdf(Base64.encodeToString(bytes, Base64.NO_WRAP), bytes.size)
        else StudyAttachment.Text(decodeUtf8(bytes))
    }

    private fun readBounded(uri: Uri): ByteArray = requireNotNull(resolver.openInputStream(uri)).use { input ->
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val count = input.read(buffer)
            if (count == -1) break
            require(output.size() + count <= MAX_FILE_BYTES) { "File larger than 5 MB" }
            output.write(buffer, 0, count)
        }
        output.toByteArray().also { require(it.isNotEmpty()) { "Empty file" } }
    }

    private fun decodeUtf8(bytes: ByteArray): String {
        val text = Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(bytes)).toString()
        require(text.isNotBlank() && text.length <= StudyPlanRequest.MAX_MATERIAL_LENGTH) { "Unsupported text file" }
        return text
    }

    private companion object {
        val PDF_MAGIC = "%PDF-".toByteArray()
    }
}
