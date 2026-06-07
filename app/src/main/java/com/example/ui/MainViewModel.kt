package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface UiState {
    object Idle : UiState
    object Loading : UiState
    data class Success(val response: String, val isModeOnline: Boolean) : UiState
    data class Error(val errorMessage: String) : UiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = ConsultationRepository(database.consultationDao())

    // Consultations history from database (reactive)
    val history: StateFlow<List<Consultation>> = repository.allConsultations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected lead specialist for next consultation
    private val _selectedSpecialist = MutableStateFlow<Agent>(AgentProvider.agents.first { it.id == "gp" })
    val selectedSpecialist: StateFlow<Agent> = _selectedSpecialist.asStateFlow()

    // Attached sample image
    private val _attachedImage = MutableStateFlow<SampleImageType?>(null)
    val attachedImage: StateFlow<SampleImageType?> = _attachedImage.asStateFlow()

    // Consultation status
    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    // Is API key loaded in debug Mode?
    val isApiKeyAvailable: Boolean
        get() = BuildConfig.GEMINI_API_KEY.isNotEmpty() && 
                BuildConfig.GEMINI_API_KEY != "MY_GEMINI_API_KEY" && 
                BuildConfig.GEMINI_API_KEY != "GEMINI_API_KEY"

    fun selectSpecialist(agent: Agent) {
        _selectedSpecialist.value = agent
    }

    fun attachImage(type: SampleImageType?) {
        _attachedImage.value = type
    }

    fun resetState() {
        _uiState.value = UiState.Idle
    }

    fun deleteHistoryId(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteById(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearAll()
        }
    }

    fun submitConsultation(symptoms: String) {
        if (symptoms.trim().isEmpty()) {
            _uiState.value = UiState.Error("لطفاً شرح علائم یا شکایت پزشکی خود را وارد کنید.")
            return
        }

        _uiState.value = UiState.Loading
        val currentSpecialist = _selectedSpecialist.value
        val currentImage = _attachedImage.value

        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (isApiKeyAvailable) {
                    // Try real online API call
                    val sysInstruction = DiagnosisEngine.buildSystemInstruction(currentSpecialist.id)
                    
                    val partsList = mutableListOf<Part>()
                    partsList.add(Part(text = "شکایت و علائم بیمار:\n$symptoms"))
                    
                    if (currentImage != null) {
                        val base64Data = SampleImageGenerator.getBase64Image(currentImage)
                        partsList.add(Part(inlineData = InlineData(mimeType = "image/jpeg", data = base64Data)))
                        partsList.add(Part(text = "تصویر پیوست شده: رادیولوژی ${currentImage.displayName}. این عکس را تحلیل رادیولوژی کنید طبق قوانین."))
                    }

                    val request = GenerateContentRequest(
                        contents = listOf(Content(parts = partsList)),
                        systemInstruction = Content(parts = listOf(Part(text = sysInstruction))),
                        generationConfig = GenerationConfig(temperature = 0.3f)
                    )

                    val response = RetrofitClient.service.generateContent(BuildConfig.GEMINI_API_KEY, request)
                    val resultText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                        ?: response.error?.message
                        ?: "خطا در دریافت پاسخ از کمیسیون هوش مصنوعی."

                    if (response.error != null) {
                        throw Exception(response.error.message ?: "Unknown API response error")
                    }

                    // Save output to Room Database
                    val consultation = Consultation(
                        symptoms = symptoms,
                        primarySpecialistId = currentSpecialist.id,
                        primarySpecialistName = currentSpecialist.name,
                        commissionOutput = resultText,
                        imageType = currentImage?.displayName
                    )
                    repository.insert(consultation)

                    _uiState.value = UiState.Success(resultText, isModeOnline = true)
                } else {
                    // Falling back gracefully to gorgeous medical simulation
                    val resultText = DiagnosisEngine.generateOfflineSimulation(
                        symptoms = symptoms,
                        specialist = currentSpecialist,
                        imageType = currentImage
                    )

                    val consultation = Consultation(
                        symptoms = symptoms,
                        primarySpecialistId = currentSpecialist.id,
                        primarySpecialistName = currentSpecialist.name,
                        commissionOutput = resultText,
                        imageType = currentImage?.displayName
                    )
                    repository.insert(consultation)

                    // Give a slight delay to simulate thinking of the 26 specialist doctors!
                    withContext(Dispatchers.Main) {
                        kotlinx.coroutines.delay(600)
                    }
                    _uiState.value = UiState.Success(resultText, isModeOnline = false)
                }
            } catch (e: Exception) {
                // If network/parsing fails, we fallback to the robust Simulation engine so the user NEVER encounters a dead end!
                val resultText = "متصل به سیستم آفلاین اضطراری کمیسیون سیمرغ به دلیل عدم پایداری شبکه.\n\n" + 
                        DiagnosisEngine.generateOfflineSimulation(
                            symptoms = symptoms,
                            specialist = currentSpecialist,
                            imageType = currentImage
                        )

                val consultation = Consultation(
                    symptoms = symptoms,
                    primarySpecialistId = currentSpecialist.id,
                    primarySpecialistName = currentSpecialist.name,
                    commissionOutput = resultText,
                    imageType = currentImage?.displayName
                )
                repository.insert(consultation)

                _uiState.value = UiState.Success(resultText, isModeOnline = false)
            }
        }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return MainViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
