package com.aistudyloop.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.aistudyloop.StudyLoopApplication
import com.aistudyloop.application.StudyLoopService
import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.GenerationProgress
import com.aistudyloop.domain.model.POINTS_PER_CORRECT_ANSWER
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.StudyAttachment
import com.aistudyloop.domain.model.StudyPlanRequest
import com.aistudyloop.domain.model.StudyProgress
import com.aistudyloop.ui.quiz.Feedback
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** One-time results of a user action. */
sealed interface StudyEvent {
    data object PlanCreated : StudyEvent
    data class DayCompleted(val dayNumber: Int) : StudyEvent
}

/** Screen state for the study loop. Business rules live in the domain; this class only coordinates. */
class StudyViewModel(private val service: StudyLoopService) : ViewModel() {
    val progress: StateFlow<StudyProgress> = service.observeProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudyProgress())

    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private val _feedback = MutableStateFlow<Feedback?>(null)
    val feedback = _feedback.asStateFlow()
    private val _attachment = MutableStateFlow<StudyAttachment?>(null)
    val attachment = _attachment.asStateFlow()
    private val _generation = MutableStateFlow<GenerationProgress?>(null)
    /** Non-null exactly while a roadmap is being generated. */
    val generation = _generation.asStateFlow()
    private val _events = Channel<StudyEvent>(Channel.BUFFERED)

    /** Finished actions the navigation reacts to; each is delivered once, also after a rotation. */
    val events: Flow<StudyEvent> = _events.receiveAsFlow()

    private var explanationJob: Job? = null

    fun today() = service.today()

    fun importFile(location: String) = launchAction { _attachment.value = service.readAttachment(location) }

    fun clearAttachment() {
        if (!_busy.value) _attachment.value = null
    }

    fun createPlan(goal: String, material: String, days: Int?, level: String, minutes: Int) = launchAction {
        _generation.value = GenerationProgress(totalDays = days ?: 0)
        try {
            service.createPlan(
                StudyPlanRequest(goal.trim(), level.trim(), days, minutes, material, _attachment.value),
                onProgress = { _generation.value = it },
            )
            _feedback.value = null
            _events.send(StudyEvent.PlanCreated)
        } finally {
            _generation.value = null
        }
    }

    fun enableReminders() = service.enableReminders()

    /** Saves the answer, shows feedback, and fetches an AI explanation for a wrong answer. */
    fun answer(quiz: Quiz, letter: String, lessonSummary: String) = launchAction {
        if (_feedback.value != null) return@launchAction
        val saved = service.answer(quiz.id, requireNotNull(AnswerLabel.fromLetter(letter)))
        if (saved.isCorrect == true) {
            _feedback.value = Feedback(saved, "Chính xác! +$POINTS_PER_CORRECT_ANSWER điểm")
        } else {
            _feedback.value = Feedback(saved, saved.explanation, loading = true)
            explanationJob = viewModelScope.launch { loadExplanation(saved, lessonSummary) }
        }
    }

    fun next() {
        explanationJob?.cancel()
        _feedback.value = null
    }

    fun completeDay(dayNumber: Int) = launchAction {
        service.completeDay(dayNumber)
        _events.send(StudyEvent.DayCompleted(dayNumber))
    }

    private suspend fun loadExplanation(quiz: Quiz, lessonSummary: String) {
        val text = try {
            service.explainMistake(quiz, lessonSummary)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            "${quiz.explanation}\nGiải thích đã lưu • AI hiện không kết nối được."
        }
        if (_feedback.value?.quiz?.id == quiz.id) _feedback.value = Feedback(quiz, text)
    }

    /** Runs one user action at a time; failures keep saved data and show a generic message. */
    private fun launchAction(action: suspend () -> Unit) {
        if (_busy.value) return
        _busy.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _error.value = "Không thể thực hiện. Kiểm tra kết nối, cấu hình server hoặc tài liệu rồi thử lại. Dữ liệu đã lưu vẫn được giữ."
            } finally {
                _busy.value = false
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                StudyViewModel((this[APPLICATION_KEY] as StudyLoopApplication).container.studyLoopService)
            }
        }
    }
}
