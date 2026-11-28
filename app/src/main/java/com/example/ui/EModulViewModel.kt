package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LabPreset
import com.example.data.LearningProgressState
import com.example.data.ModuleContentRepository
import com.example.data.ProgressPreferencesRepository
import com.example.data.RealWorldRmeProblem
import com.example.data.StatisticsEngine
import com.example.data.StatisticsSummary
import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "EModulViewModel"

enum class LabChartMode(val label: String) {
    BAR_WITH_MEAN("Diagram Batang"),
    DOT_PLOT_FULCRUM("Titik Kesetimbangan"),
    BOX_PLOT("Diagram Kotak-Garis")
}

data class LabUiState(
    val activePresetId: String? = "uang_saku",
    val title: String = "Uang Saku 8A (rb)",
    val unit: String = "rb",
    val contextDescription: String = ModuleContentRepository.labPresets.first().contextDescription,
    val dataValues: List<Double> = ModuleContentRepository.labPresets.first().values,
    val summary: StatisticsSummary? = StatisticsEngine.analyze(ModuleContentRepository.labPresets.first().values),
    val chartMode: LabChartMode = LabChartMode.BAR_WITH_MEAN,
    val inputError: String? = null
)

data class QuizUiState(
    val currentQuestionIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val isSubmitted: Boolean = false,
    val score: Int = 0
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

data class RmeTutorChatUiState(
    val selectedProblemId: String = ModuleContentRepository.realWorldProblems.first().id,
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "welcome",
            isUser = false,
            text = "Halo! Saya Tutor Statistika RME. Pilih salah satu masalah kontekstual di atas atau tulis pertanyaanmu tentang Mean, Median, Modus, Kuartil, atau Pencilan—kita pecahkan bersama langkah demi langkah dari situasi nyatanya!"
        )
    ),
    val isGenerating: Boolean = false,
    val errorMessage: String? = null
)

class EModulViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = ProgressPreferencesRepository(application.applicationContext)

    val progressState: StateFlow<LearningProgressState> = prefsRepo.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LearningProgressState()
    )

    private val _labState = MutableStateFlow(LabUiState())
    val labState: StateFlow<LabUiState> = _labState.asStateFlow()

    private val _quizState = MutableStateFlow(QuizUiState())
    val quizState: StateFlow<QuizUiState> = _quizState.asStateFlow()

    private val _tutorChatState = MutableStateFlow(RmeTutorChatUiState())
    val tutorChatState: StateFlow<RmeTutorChatUiState> = _tutorChatState.asStateFlow()

    private val _glossaryQuery = MutableStateFlow("")
    val glossaryQuery: StateFlow<String> = _glossaryQuery.asStateFlow()

    private val _selectedGlossaryCategory = MutableStateFlow("Semua")
    val selectedGlossaryCategory: StateFlow<String> = _selectedGlossaryCategory.asStateFlow()

    val filteredGlossary = combine(_glossaryQuery, _selectedGlossaryCategory) { query, category ->
        ModuleContentRepository.glossaryItems.filter { item ->
            val matchesCategory = category == "Semua" || item.category == category
            val matchesQuery = query.isBlank() ||
                item.term.contains(query, ignoreCase = true) ||
                item.definition.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ModuleContentRepository.glossaryItems
    )

    // Lazy Firebase AI Logic model with RME Tutor system instruction
    private val rmeTutorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    "Kamu adalah Tutor Matematika SMP Kelas VIII yang ahli dalam pendekatan " +
                        "Realistic Mathematics Education (RME / PMRI) untuk materi Statistika " +
                        "(Mean, Median, Modus, Jangkauan, Kuartil Q1/Q2/Q3, Jangkauan Interkuartil, " +
                        "Simpangan Kuartil, dan Pencilan/Outlier). " +
                        "Gunakan bahasa Indonesia yang ramah, jelas, dan mendorong siswa berpikir. " +
                        "Selalu mulai dari konteks masalah dunia nyata (matematisasi horizontal) sebelum " +
                        "menuju rumus formal (matematisasi vertikal). Saat siswa bertanya soal, " +
                        "berikan bimbingan bertahap dan pertanyaan pemantik singkat agar siswa aktif " +
                        "menemukan kesimpulannya sendiri."
                )
            }
        )
    }

    private var chatSession: Chat? = null
    private var messageCounter = 0

    private fun getOrCreateChatSession(): Chat {
        return chatSession ?: rmeTutorModel.startChat(
            history = listOf(
                content("user") {
                    text("Halo Tutor RME, saya siswa kelas VIII yang sedang belajar Statistika.")
                },
                content("model") {
                    text(
                        "Halo! Saya siap mendampingimu belajar Statistika dengan pendekatan RME. " +
                            "Ceritakan masalah nyata atau data yang sedang kamu amati, lalu kita temukan maknanya bersama!"
                    )
                }
            )
        ).also { chatSession = it }
    }

    fun selectRealWorldProblem(problemId: String) {
        _tutorChatState.update { it.copy(selectedProblemId = problemId) }
    }

    fun loadProblemIntoLab(problem: RealWorldRmeProblem) {
        _labState.value = LabUiState(
            activePresetId = null,
            title = problem.title,
            unit = problem.unit,
            contextDescription = problem.contextStory,
            dataValues = problem.values,
            summary = StatisticsEngine.analyze(problem.values),
            chartMode = _labState.value.chartMode,
            inputError = null
        )
    }

    fun sendTutorMessage(rawMessage: String) {
        val trimmed = rawMessage.trim()
        if (trimmed.isEmpty() || _tutorChatState.value.isGenerating) return

        val userMsgId = "u_${++messageCounter}"
        val modelMsgId = "m_${++messageCounter}"

        _tutorChatState.update { state ->
            state.copy(
                messages = state.messages +
                    ChatMessage(id = userMsgId, isUser = true, text = trimmed) +
                    ChatMessage(id = modelMsgId, isUser = false, text = "", isStreaming = true),
                isGenerating = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val accumulated = StringBuilder()
            try {
                val session = getOrCreateChatSession()
                withTimeout(60_000L) {
                    session.sendMessageStream(trimmed).collect { chunk ->
                        val part = chunk.text.orEmpty()
                        if (part.isNotEmpty()) {
                            accumulated.append(part)
                            val partialText = accumulated.toString()
                            _tutorChatState.update { state ->
                                state.copy(
                                    messages = state.messages.map { msg ->
                                        if (msg.id == modelMsgId) {
                                            msg.copy(text = partialText, isStreaming = true)
                                        } else msg
                                    }
                                )
                            }
                        }
                    }
                }

                val finalText = accumulated.toString().trim()
                if (finalText.isEmpty()) {
                    _tutorChatState.update { state ->
                        state.copy(
                            messages = state.messages.filterNot { it.id == modelMsgId },
                            isGenerating = false,
                            errorMessage = "Tutor tidak menerima jawaban dari model. Coba kirim ulang pertanyaanmu."
                        )
                    }
                } else {
                    _tutorChatState.update { state ->
                        state.copy(
                            messages = state.messages.map { msg ->
                                if (msg.id == modelMsgId) {
                                    msg.copy(text = finalText, isStreaming = false)
                                } else msg
                            },
                            isGenerating = false
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Tutor chat timed out", e)
                _tutorChatState.update { state ->
                    state.copy(
                        messages = state.messages.filterNot { it.id == modelMsgId && it.text.isBlank() },
                        isGenerating = false,
                        errorMessage = "Waktu permintaan habis (60 detik). Periksa koneksi internet lalu coba lagi."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tutor chat failed", e)
                _tutorChatState.update { state ->
                    state.copy(
                        messages = state.messages.filterNot { it.id == modelMsgId && it.text.isBlank() },
                        isGenerating = false,
                        errorMessage = e.localizedMessage ?: "Gagal menghubungi Tutor RME."
                    )
                }
            }
        }
    }

    fun resetTutorChat() {
        chatSession = null
        _tutorChatState.update { current ->
            RmeTutorChatUiState(selectedProblemId = current.selectedProblemId)
        }
    }

    fun dismissTutorError() {
        _tutorChatState.update { it.copy(errorMessage = null) }
    }

    fun toggleLessonCompleted(lessonId: String, completed: Boolean) {
        viewModelScope.launch {
            prefsRepo.toggleLessonCompleted(lessonId, completed)
        }
    }

    fun markExplorationDone(lessonId: String) {
        viewModelScope.launch {
            prefsRepo.markExplorationDone(lessonId)
        }
    }

    fun toggleDarkMode(currentDark: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDarkMode(!currentDark)
        }
    }

    // --- Lab Data Actions ---
    fun selectLabPreset(preset: LabPreset) {
        _labState.value = LabUiState(
            activePresetId = preset.id,
            title = preset.title,
            unit = preset.unit,
            contextDescription = preset.contextDescription,
            dataValues = preset.values,
            summary = StatisticsEngine.analyze(preset.values),
            chartMode = _labState.value.chartMode,
            inputError = null
        )
    }

    fun setLabChartMode(mode: LabChartMode) {
        _labState.update { it.copy(chartMode = mode) }
    }

    fun addLabValue(rawInput: String) {
        val normalized = rawInput.trim().replace(',', '.')
        val parsed = normalized.toDoubleOrNull()
        if (parsed == null || parsed.isNaN() || parsed.isInfinite()) {
            _labState.update { it.copy(inputError = "Masukkan angka yang valid, misalnya 15 atau 12.5") }
            return
        }
        if (parsed < 0 || parsed > 1000) {
            _labState.update { it.copy(inputError = "Gunakan nilai antara 0 hingga 1000 agar grafik tetap terbaca jelas.") }
            return
        }
        val current = _labState.value
        if (current.dataValues.size >= 24) {
            _labState.update { it.copy(inputError = "Maksimal 24 titik data di Lab Data.") }
            return
        }
        val updated = current.dataValues + parsed
        _labState.update {
            it.copy(
                activePresetId = null,
                dataValues = updated,
                summary = StatisticsEngine.analyze(updated),
                inputError = null
            )
        }
    }

    fun addSampleOutlierToLab() {
        val current = _labState.value
        val baseMax = current.dataValues.maxOrNull() ?: 20.0
        val baseMin = current.dataValues.minOrNull() ?: 5.0
        val outlierValue = kotlin.math.round((baseMax + maxOf(15.0, (baseMax - baseMin) * 1.6)) * 10) / 10.0
        if (current.dataValues.size >= 24) {
            _labState.update { it.copy(inputError = "Maksimal 24 titik data di Lab Data.") }
            return
        }
        val updated = current.dataValues + outlierValue
        _labState.update {
            it.copy(
                activePresetId = null,
                dataValues = updated,
                summary = StatisticsEngine.analyze(updated),
                inputError = null
            )
        }
    }

    fun removeLabValueAt(index: Int) {
        val current = _labState.value
        if (index !in current.dataValues.indices) return
        val updated = current.dataValues.toMutableList().apply { removeAt(index) }
        _labState.update {
            it.copy(
                activePresetId = null,
                dataValues = updated,
                summary = StatisticsEngine.analyze(updated),
                inputError = null
            )
        }
    }

    fun clearLabValues() {
        _labState.update {
            it.copy(
                activePresetId = null,
                title = "Data Mandiri",
                unit = "satuan",
                contextDescription = "Tambahkan minimal 3 angka untuk mulai mengeksplorasi pemusatan dan penyebaran data.",
                dataValues = emptyList(),
                summary = null,
                inputError = null
            )
        }
    }

    // --- Quiz Actions ---
    fun selectQuizAnswer(questionId: Int, optionIndex: Int) {
        if (_quizState.value.isSubmitted) return
        _quizState.update { state ->
            state.copy(selectedAnswers = state.selectedAnswers + (questionId to optionIndex))
        }
    }

    fun goToQuizQuestion(index: Int) {
        val total = ModuleContentRepository.quizQuestions.size
        if (index in 0 until total) {
            _quizState.update { it.copy(currentQuestionIndex = index) }
        }
    }

    fun submitQuiz() {
        val questions = ModuleContentRepository.quizQuestions
        val answers = _quizState.value.selectedAnswers
        val correctCount = questions.count { q -> answers[q.id] == q.correctIndex }
        val score = (correctCount * 100) / questions.size
        _quizState.update {
            it.copy(isSubmitted = true, score = score)
        }
        viewModelScope.launch {
            prefsRepo.saveQuizScore(score)
        }
    }

    fun resetQuiz() {
        _quizState.value = QuizUiState()
    }

    // --- Glossary Actions ---
    fun updateGlossaryQuery(query: String) {
        _glossaryQuery.value = query
    }

    fun selectGlossaryCategory(category: String) {
        _selectedGlossaryCategory.value = category
    }
}
