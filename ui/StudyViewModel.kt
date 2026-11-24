package com.aistudyloop.ui

import android.app.Application
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aistudyloop.data.*
import com.aistudyloop.workers.DailyWorker
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.io.ByteArrayOutputStream

data class StudyState(val goal: Goal? = null, val days: List<RoadmapDay> = emptyList(), val quizzes: List<DailyQuiz> = emptyList())
data class Feedback(val quiz: DailyQuiz, val text: String, val loading: Boolean = false)

class StudyViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StudyRepository(AppDatabase.get(application), StudyApi.create())
    val state = combine(repository.dao.observeGoal(), repository.dao.observeDays(), repository.dao.observeQuizzes()) { goal, days, quizzes ->
        StudyState(goal, days, quizzes)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudyState())
    val busy = MutableStateFlow(false)
    val error = MutableStateFlow<String?>(null)
    val feedback = MutableStateFlow<Feedback?>(null)
    val attachment = MutableStateFlow<String?>(null)
    private var pdf: String? = null
    private var fileText = ""
    private var explanationJob: Job? = null

    private fun launchAction(action: suspend () -> Unit) {
        if (busy.value) return
        busy.value = true
        error.value = null
        viewModelScope.launch {
            try { action() }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { error.value = "Không thể thực hiện. Kiểm tra kết nối, cấu hình server hoặc tài liệu rồi thử lại. Dữ liệu đã lưu vẫn được giữ." }
            finally { busy.value = false }
        }
    }

    fun importFile(uri: Uri) = launchAction {
        val (isPdf, bytes) = withContext(Dispatchers.IO) {
            val resolver = getApplication<Application>().contentResolver
            val type = resolver.getType(uri)
            val bytes = requireNotNull(resolver.openInputStream(uri)).use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                while (true) {
                    val count = input.read(buffer)
                    if (count == -1) break
                    require(output.size() + count <= 5_000_000)
                    output.write(buffer, 0, count)
                }
                output.toByteArray()
            }
            require(bytes.isNotEmpty() && bytes.size <= 5_000_000)
            val isPdf = bytes.take(5).toByteArray().contentEquals("%PDF-".toByteArray())
            require(type != "application/pdf" || isPdf)
            isPdf to bytes
        }
        if (isPdf) {
            pdf = Base64.encodeToString(bytes, Base64.NO_WRAP)
            fileText = ""
            attachment.value = "PDF (${bytes.size / 1024} KB)"
        } else {
            val text = Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString()
            require(text.isNotBlank() && text.length <= 100_000)
            fileText = text
            pdf = null
            attachment.value = "Text (${text.length} ký tự)"
        }
    }

    fun clearAttachment() { if (!busy.value) { pdf = null; fileText = ""; attachment.value = null } }

    fun generate(goal: String, material: String, days: Int, level: String, minutes: Int) = launchAction {
        repository.generate(goal.trim(), listOf(material, fileText).filter { it.isNotBlank() }.joinToString("\n"), days, pdf, level, minutes)
        feedback.value = null
        DailyWorker.schedule(getApplication())
    }

    fun answer(quiz: DailyQuiz, label: String, summary: String) = launchAction {
        if (feedback.value != null) return@launchAction
        val saved = repository.answer(quiz.id, label)
        feedback.value = Feedback(saved, if (saved.isCorrect == true) "Chính xác! +10 điểm" else saved.explanation, saved.isCorrect == false)
        if (saved.isCorrect == false) {
            explanationJob = viewModelScope.launch {
                try {
                    val explanation = repository.explain(saved, summary)
                    if (feedback.value?.quiz?.id == saved.id) feedback.value = Feedback(saved, explanation)
                } catch (cancelled: CancellationException) { throw cancelled }
                catch (_: Exception) {
                    if (feedback.value?.quiz?.id == saved.id) feedback.value = Feedback(saved, "${saved.explanation}\nGiải thích đã lưu • AI hiện không kết nối được.")
                }
            }
        }
    }

    fun next() { explanationJob?.cancel(); feedback.value = null }
    fun complete(day: Int) = launchAction { repository.complete(day) }
}
