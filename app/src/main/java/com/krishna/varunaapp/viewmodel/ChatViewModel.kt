package com.krishna.varunaapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishna.varunaapp.data.models.Disease
import com.krishna.varunaapp.data.models.IntentType
import com.krishna.varunaapp.data.models.Message
import com.krishna.varunaapp.data.remote.LocalChatRepository
import com.krishna.varunaapp.utils.IntentDetector
import com.krishna.varunaapp.utils.ResponseGenerator
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ChatViewModel(private val repository: LocalChatRepository) : ViewModel() {

    private val intentDetector = IntentDetector()
    private val responseGenerator = ResponseGenerator()

    private val _messages = MutableLiveData<List<Message>>()
    val messages: LiveData<List<Message>> = _messages

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    private var diseases: List<Disease> = emptyList()
    private val userId = "local_user"

    init {
        loadDiseases()
        addBotMessage(responseGenerator.generateGreeting())
    }

    private fun loadDiseases() {
        viewModelScope.launch {
            _isLoading.value = true

            repository.fetchDiseases().fold(
                onSuccess = { fetchedDiseases ->
                    diseases = fetchedDiseases
                    _isLoading.value = false
                },
                onFailure = {
                    diseases = repository.getCachedDiseases()
                    if (diseases.isEmpty()) {
                        _error.value = "Unable to load disease data. Please check that water_ai_data.json exists in assets folder."
                    }
                    _isLoading.value = false
                }
            )
        }
    }

    fun sendMessage(userMessage: String) {
        if (userMessage.isBlank()) return

        val userMsg = Message(
            id = System.currentTimeMillis().toString(),
            sender = "user",
            message = userMessage,
            isBot = false
        )

        addMessage(userMsg)
        saveChatToLocal(userMsg)

        viewModelScope.launch {
            delay(500)
            processUserMessage(userMessage)
        }
    }

    private suspend fun processUserMessage(userMessage: String) {
        if (diseases.isEmpty()) {
            val cachedDiseases = repository.getCachedDiseases()
            if (cachedDiseases.isNotEmpty()) {
                diseases = cachedDiseases
            } else {
                addBotMessage("I'm having trouble accessing my knowledge base. Please ensure water_ai_data.json is in the assets folder.")
                return
            }
        }

        val intent = intentDetector.detectIntent(userMessage)

        val response = when (intent.type) {
            IntentType.GREETING -> {
                responseGenerator.generateGreeting()
            }
            IntentType.DISEASE_QUERY -> {
                handleDiseaseQuery(intent.extractedDiseases)
            }
            IntentType.SYMPTOM_QUERY -> {
                handleSymptomQuery(intent.extractedSymptoms)
            }
            IntentType.PREVENTION_QUERY -> {
                responseGenerator.generatePreventionInfo(diseases)
            }
            IntentType.WATER_SAFETY -> {
                responseGenerator.generateWaterSafetyInfo()
            }
            IntentType.HYGIENE -> {
                responseGenerator.generateHygieneInfo()
            }
            IntentType.EMERGENCY -> {
                responseGenerator.generateEmergencyInfo()
            }
            IntentType.UNKNOWN -> {
                responseGenerator.generateUnknownResponse()
            }
        }

        addBotMessage(response)
    }

    private fun handleDiseaseQuery(diseaseNames: List<String>): String {
        val matchedDiseases = diseases.filter { disease ->
            diseaseNames.any { queryDisease ->
                disease.keywords.any { it.contains(queryDisease, ignoreCase = true) } ||
                        disease.name.contains(queryDisease, ignoreCase = true)
            }
        }

        return if (matchedDiseases.isNotEmpty()) {
            matchedDiseases.joinToString("\n\n---\n\n") { disease ->
                responseGenerator.generateDiseaseInfo(disease)
            }
        } else {
            "I couldn't find information about that specific disease. I have information about: Cholera, Typhoid, Dysentery, Hepatitis A & E, Diarrhea, and Giardiasis.\n\nPlease ask about one of these diseases."
        }
    }

    private fun handleSymptomQuery(symptoms: List<String>): String {
        val response = responseGenerator.generateSymptomResponse(symptoms, diseases)
        return response.message
    }

    private fun addMessage(message: Message) {
        val currentMessages = _messages.value.orEmpty().toMutableList()
        currentMessages.add(message)
        _messages.value = currentMessages
    }

    private fun addBotMessage(text: String) {
        val botMsg = Message(
            id = System.currentTimeMillis().toString(),
            sender = "bot",
            message = text,
            isBot = true
        )
        addMessage(botMsg)
        saveChatToLocal(botMsg)
    }

    private fun saveChatToLocal(message: Message) {
        viewModelScope.launch {
            repository.saveChatMessage(userId, message)
        }
    }
}



//import androidx.lifecycle.LiveData
//import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.google.firebase.auth.FirebaseAuth
//import com.krishna.varunaapp.data.models.Disease
//import com.krishna.varunaapp.data.models.IntentType
//import com.krishna.varunaapp.data.models.Message
//import com.krishna.varunaapp.data.remote.ChatRepository
//import com.krishna.varunaapp.utils.IntentDetector
//import com.krishna.varunaapp.utils.ResponseGenerator
//import kotlinx.coroutines.delay
//import kotlinx.coroutines.launch
//
//class ChatViewModel(private val repository: ChatRepository) : ViewModel() {
//
//    private val intentDetector = IntentDetector()
//    private val responseGenerator = ResponseGenerator()
//
//    private val _messages = MutableLiveData<List<Message>>()
//    val messages: LiveData<List<Message>> = _messages
//
//    private val _isLoading = MutableLiveData<Boolean>()
//    val isLoading: LiveData<Boolean> = _isLoading
//
//    private val _error = MutableLiveData<String>()
//    val error: LiveData<String> = _error
//
//    private var diseases: List<Disease> = emptyList()
//    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "anonymous"
//
//    init {
//        loadDiseases()
//        addBotMessage(responseGenerator.generateGreeting())
//    }
//
//    private fun loadDiseases() {
//        viewModelScope.launch {
//            _isLoading.value = true
//
//            repository.fetchDiseases().fold(
//                onSuccess = { fetchedDiseases ->
//                    diseases = fetchedDiseases
//                    _isLoading.value = false
//                },
//                onFailure = {
//                    diseases = repository.getCachedDiseases()
//                    if (diseases.isEmpty()) {
//                        _error.value = "Unable to load disease data. Please check your internet connection."
//                    }
//                    _isLoading.value = false
//                }
//            )
//        }
//    }
//
//    fun sendMessage(userMessage: String) {
//        if (userMessage.isBlank()) return
//
//        val userMsg = Message(
//            id = System.currentTimeMillis().toString(),
//            sender = "user",
//            message = userMessage,
//            isBot = false
//        )
//
//        addMessage(userMsg)
//        saveChatToFirebase(userMsg)
//
//        viewModelScope.launch {
//            delay(500)
//            processUserMessage(userMessage)
//        }
//    }
//
//    private suspend fun processUserMessage(userMessage: String) {
//        if (diseases.isEmpty()) {
//            val cachedDiseases = repository.getCachedDiseases()
//            if (cachedDiseases.isNotEmpty()) {
//                diseases = cachedDiseases
//            } else {
//                addBotMessage("I'm having trouble accessing my knowledge base. Please check your internet connection and try again.")
//                return
//            }
//        }
//
//        val intent = intentDetector.detectIntent(userMessage)
//
//        val response = when (intent.type) {
//            IntentType.GREETING -> {
//                responseGenerator.generateGreeting()
//            }
//            IntentType.DISEASE_QUERY -> {
//                handleDiseaseQuery(intent.extractedDiseases)
//            }
//            IntentType.SYMPTOM_QUERY -> {
//                handleSymptomQuery(intent.extractedSymptoms)
//            }
//            IntentType.PREVENTION_QUERY -> {
//                responseGenerator.generatePreventionInfo(diseases)
//            }
//            IntentType.WATER_SAFETY -> {
//                responseGenerator.generateWaterSafetyInfo()
//            }
//            IntentType.HYGIENE -> {
//                responseGenerator.generateHygieneInfo()
//            }
//            IntentType.EMERGENCY -> {
//                responseGenerator.generateEmergencyInfo()
//            }
//            IntentType.UNKNOWN -> {
//                responseGenerator.generateUnknownResponse()
//            }
//        }
//
//        addBotMessage(response)
//    }
//
//    private fun handleDiseaseQuery(diseaseNames: List<String>): String {
//        val matchedDiseases = diseases.filter { disease ->
//            diseaseNames.any { queryDisease ->
//                disease.keywords.any { it.contains(queryDisease, ignoreCase = true) } ||
//                        disease.name.contains(queryDisease, ignoreCase = true)
//            }
//        }
//
//        return if (matchedDiseases.isNotEmpty()) {
//            matchedDiseases.joinToString("\n\n---\n\n") { disease ->
//                responseGenerator.generateDiseaseInfo(disease)
//            }
//        } else {
//            "I couldn't find information about that specific disease. I have information about: Cholera, Typhoid, Dysentery, Hepatitis A & E, Diarrhea, and Giardiasis.\n\nPlease ask about one of these diseases."
//        }
//    }
//
//    private fun handleSymptomQuery(symptoms: List<String>): String {
//        val response = responseGenerator.generateSymptomResponse(symptoms, diseases)
//        return response.message
//    }
//
//    private fun addMessage(message: Message) {
//        val currentMessages = _messages.value.orEmpty().toMutableList()
//        currentMessages.add(message)
//        _messages.value = currentMessages
//    }
//
//    private fun addBotMessage(text: String) {
//        val botMsg = Message(
//            id = System.currentTimeMillis().toString(),
//            sender = "bot",
//            message = text,
//            isBot = true
//        )
//        addMessage(botMsg)
//        saveChatToFirebase(botMsg)
//    }
//
//    private fun saveChatToFirebase(message: Message) {
//        viewModelScope.launch {
//            repository.saveChatMessage(userId, message)
//        }
//    }
//}
