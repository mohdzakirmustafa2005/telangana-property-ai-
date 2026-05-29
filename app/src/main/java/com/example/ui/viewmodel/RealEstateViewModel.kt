package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ChatMessageEntity
import com.example.data.local.InquiryEntity
import com.example.data.model.Property
import com.example.data.model.SamplePropertyData
import com.example.data.repository.RealEstateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RealEstateViewModel(private val repository: RealEstateRepository) : ViewModel() {

    // Properties list
    val propertiesList: List<Property> = SamplePropertyData.listings

    // Saved property IDs
    val savedPropertyIds: StateFlow<List<String>> = repository.savedPropertyIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Inquiry (Leads) list
    val inquiriesList: StateFlow<List<InquiryEntity>> = repository.inquiriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Chat history
    val chatMessages: StateFlow<List<ChatMessageEntity>> = repository.chatMessagesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- State variables for UI ---

    // Chat states
    private val _chatLoading = MutableStateFlow(false)
    val chatLoading: StateFlow<Boolean> = _chatLoading.asStateFlow()

    // Ad copy states
    private val _generatedAdCopy = MutableStateFlow("")
    val generatedAdCopy: StateFlow<String> = _generatedAdCopy.asStateFlow()

    private val _adCopyLoading = MutableStateFlow(false)
    val adCopyLoading: StateFlow<Boolean> = _adCopyLoading.asStateFlow()

    // Property assessment states
    private val _assessmentResult = MutableStateFlow<Map<String, String>>(emptyMap()) // map propertyId -> result string
    val assessmentResult: StateFlow<Map<String, String>> = _assessmentResult.asStateFlow()

    private val _assessmentLoading = MutableStateFlow<Map<String, Boolean>>(emptyMap()) // map propertyId -> is loading
    val assessmentLoading: StateFlow<Map<String, Boolean>> = _assessmentLoading.asStateFlow()

    // Default chat prompts for templates
    val sampleChatTemplates = listOf(
        "HMDA vs DTCP Approval layout differences",
        "Explain registration stamp duty in Telangana",
        "Developing areas with high resale near Warangal",
        "Estimated budget for a 2BHK in Kukatpally, Hyd"
    )

    // --- Actions ---

    fun toggleBookmark(propertyId: String) {
        viewModelScope.launch {
            val isCurrentlySaved = savedPropertyIds.value.contains(propertyId)
            repository.toggleBookmark(propertyId, isCurrentlySaved)
        }
    }

    fun submitBrokerLead(
        propertyId: String,
        propertyTitle: String,
        propertyPrice: String,
        propertyLocation: String,
        name: String,
        phone: String,
        email: String,
        remarks: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.submitInquiry(
                propertyId = propertyId,
                propertyTitle = propertyTitle,
                propertyPrice = propertyPrice,
                propertyLocation = propertyLocation,
                userName = name,
                userPhone = phone,
                userEmail = email,
                remarks = remarks
            )
            onSuccess()
        }
    }

    fun deleteInquiry(id: Int) {
        viewModelScope.launch {
            repository.deleteInquiry(id)
        }
    }

    fun sendChatMessage(text: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            // 1. Save user message
            repository.saveChatMessage("user", text)
            _chatLoading.value = true

            // Fetch current conversation context
            val currentHistory = chatMessages.value

            // 2. Ask Gemini
            val reply = repository.askGemini(text, currentHistory)

            // 3. Save assistant reply
            repository.saveChatMessage("assistant", reply)
            _chatLoading.value = false
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChatHistory()
        }
    }

    fun generateAd(
        type: String,
        location: String,
        area: String,
        keyLandmarks: String,
        price: String,
        contactNum: String
    ) {
        viewModelScope.launch {
            _adCopyLoading.value = true
            _generatedAdCopy.value = ""
            val adResult = repository.generateAdCopy(
                type = type,
                location = location,
                area = area,
                keyLandmarks = keyLandmarks,
                price = price,
                contactNum = contactNum
            )
            _generatedAdCopy.value = adResult
            _adCopyLoading.value = false
        }
    }

    fun runPropertyAIReview(property: Property) {
        viewModelScope.launch {
            _assessmentLoading.value = _assessmentLoading.value + (property.id to true)
            val result = repository.runPropertyAssessment(property)
            _assessmentResult.value = _assessmentResult.value + (property.id to result)
            _assessmentLoading.value = _assessmentLoading.value + (property.id to false)
        }
    }
}

class RealEstateViewModelFactory(private val repository: RealEstateRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RealEstateViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RealEstateViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
