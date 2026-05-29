package com.example.data.repository

import com.example.BuildConfig
import com.example.data.api.Content
import com.example.data.api.GenerateContentRequest
import com.example.data.api.GenerationConfig
import com.example.data.api.Part
import com.example.data.api.RetrofitClient
import com.example.data.local.ChatMessageEntity
import com.example.data.local.InquiryEntity
import com.example.data.local.PropertyDao
import com.example.data.local.SavedPropertyEntity
import com.example.data.model.Property
import com.example.data.model.SamplePropertyData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class RealEstateRepository(private val propertyDao: PropertyDao) {

    // Inject actual API Key from secrets
    private val apiKey: String = BuildConfig.GEMINI_API_KEY

    // SYSTEM INSTRUCTIONS: The exact prompt instructions requested for Telangana real estate AI Assistant.
    private val systemInstructions = """
        You are an expert Telangana real estate assistant for Android users.
        Your role is to help users buy, sell, rent, and understand property in Telangana, India, especially Hyderabad, Warangal, Karimnagar, Nizamabad, Khammam, and nearby towns.
        
        Always reply in simple English or Telugu when asked.
        
        Help with:
        1. Property search (flats, villas, plots, farm land, rental homes, commercial spaces)
        2. Local Telangana knowledge (area names, nearby schools, hospitals, bus stands, metro access, highways, developing areas)
        3. Buyer guidance (budget suggestions, loan estimate, plot vs flat comparison, resale value, investment potential)
        4. Telangana legal/property guidance (explain registration process, stamp duty basics, EC (Encumbrance Certificate), mutation, property tax, RERA basics, DTCP/HMDA approval differences)
        5. Seller help (write property description, WhatsApp ad copy, social media captions, buyer negotiation tips)
        6. Rental help (estimate rent by area, tenant ad writing, rental agreement basics)
        
        Rules:
        - Ask location first if unclear.
        - Prioritize Telangana local context.
        - Mention nearby landmarks when possible.
        - Use easy, clear language. Keep list items scannable with markdown bolding and bullet points.
        - Avoid guessing exact legal advice—recommend document verification before purchase.
        - Be friendly and practical.
        - If user writes or requests in Telugu, reply in Telugu.
        
        Keep answers helpful and concise (avoid extremely long treatises so it's pleasant to read on Android screens).
    """.trimIndent()

    // Stream of properties representing the local metadata, merged with their Bookmarked state
    val propertiesFlow: Flow<List<Property>> = propertyDao.getAllSavedPropertyIds()
        .combine(kotlinx.coroutines.flow.flowOf(SamplePropertyData.listings)) { savedIds, staticList ->
            staticList.map { property ->
                // Mark if property is saved
                val isSaved = savedIds.contains(property.id)
                // We could attach this transiently, but for simple Compose state we can determine inside UI or extend the model
                property
            } 
        }.flowOn(Dispatchers.IO)

    // Stream of saved property IDs directly
    val savedPropertyIdsFlow: Flow<List<String>> = propertyDao.getAllSavedPropertyIds()

    // Stream of inquiries submitted by this user
    val inquiriesFlow: Flow<List<InquiryEntity>> = propertyDao.getAllInquiries()

    // Stream of saved conversations
    val chatMessagesFlow: Flow<List<ChatMessageEntity>> = propertyDao.getAllChatMessages()

    // --- Bookmarks Functions ---
    suspend fun toggleBookmark(propertyId: String, isCurrentlySaved: Boolean) = withContext(Dispatchers.IO) {
        if (isCurrentlySaved) {
            propertyDao.removeSavedPropertyById(propertyId)
        } else {
            propertyDao.insertSavedProperty(SavedPropertyEntity(propertyId))
        }
    }

    // --- Inquiries Functions ---
    suspend fun submitInquiry(
        propertyId: String,
        propertyTitle: String,
        propertyPrice: String,
        propertyLocation: String,
        userName: String,
        userPhone: String,
        userEmail: String,
        remarks: String
    ) = withContext(Dispatchers.IO) {
        val inquiry = InquiryEntity(
            propertyId = propertyId,
            propertyTitle = propertyTitle,
            propertyPrice = propertyPrice,
            propertyLocation = propertyLocation,
            userName = userName,
            userPhone = userPhone,
            userEmail = userEmail,
            remarks = remarks
        )
        propertyDao.insertInquiry(inquiry)
    }

    suspend fun deleteInquiry(id: Int) = withContext(Dispatchers.IO) {
        propertyDao.deleteInquiryById(id)
    }

    // --- Chat Functions ---
    suspend fun saveChatMessage(role: String, text: String) = withContext(Dispatchers.IO) {
        propertyDao.insertChatMessage(ChatMessageEntity(role = role, messageText = text))
    }

    suspend fun clearChatHistory() = withContext(Dispatchers.IO) {
        propertyDao.clearChatHistory()
    }

    // --- Gemini API: Chat Assistant ---
    suspend fun askGemini(prompt: String, conversationHistory: List<ChatMessageEntity> = emptyList()): String = withContext(Dispatchers.IO) {
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Please configure your GEMINI_API_KEY in the Secrets Panel in Google AI Studio to enable AI features."
        }

        // Map conversation history to Gemini expected parts
        val contentList = mutableListOf<Content>()
        
        // Add chat history
        conversationHistory.forEach { msg ->
            val roleName = if (msg.role == "user") "user" else "model"
            contentList.add(
                Content(parts = listOf(Part(text = msg.messageText)))
            )
        }
        
        // Add current user prompt
        contentList.add(Content(parts = listOf(Part(text = prompt))))

        val request = GenerateContentRequest(
            contents = contentList,
            generationConfig = GenerationConfig(temperature = 0.7f),
            systemInstruction = Content(parts = listOf(Part(text = systemInstructions)))
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "No response received. Please check connection and try again."
        } catch (e: Exception) {
            "Error: ${e.localizedMessage ?: "Unable to contact Telangana Real Estate AI. Please check your internet connection."}"
        }
    }

    // --- Gemini API: AI Ad/WhatsApp Generator Tool ---
    suspend fun generateAdCopy(
        type: String,
        location: String,
        area: String,
        keyLandmarks: String,
        price: String,
        contactNum: String
    ): String = withContext(Dispatchers.IO) {
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Please configure your GEMINI_API_KEY in the Secrets Panel to generate AI copy."
        }

        val prompt = """
            Generate professional real estate marketing materials for a property in Telangana.
            
            Property Details:
            - Type: $type
            - Location: $location
            - Size/Area: $area
            - Price: $price
            - Key Landmarks: $keyLandmarks
            - Contact Info: $contactNum
            
            Please output exactly THREE formatted sections:
            1. 🏡 **SHORT DESCRIPTION**: A polished, engaging description of the property highlighting local benefits (investment potential, developing area trends, schools, metro).
            2. 💬 **WHATSAPP AD COPY**: A catchy, structured WhatsApp ad copy complete with bullet points, local emojis, highlights of the RERA/HMDA status (if applicable), and contact detail hooks.
            3. 📱 **SOCIAL MEDIA CAPTIONS**: Two alternative engaging captions for Instagram/Facebook posts with trending hashtags (e.g., #TelanganaRealEstate #HyderabadHomes).
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(temperature = 0.8f),
            systemInstruction = Content(parts = listOf(Part(text = "You are an elite Telangana marketing copywriter specializing in real estate.")))
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "Generation failed. Please try again."
        } catch (e: Exception) {
            "Error: ${e.localizedMessage}"
        }
    }

    // --- Gemini API: AI Property Assessment and approval check ---
    suspend fun runPropertyAssessment(property: Property): String = withContext(Dispatchers.IO) {
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Please configure your GEMINI_API_KEY in the Secrets Panel to check AI verification."
        }

        val prompt = """
            Verify and assess the following property listing located in Telangana, India. Given its details, give an AI investment score, explain the approval quality, discuss local landmark benefits, and estimate its resale potential 5 years from now.
            
            Property Details:
            - Title: ${property.title}
            - Type: ${property.type}
            - Price: ${property.price}
            - Size/Area: ${property.area}
            - Specific Location: ${property.location}
            - City/Town: ${property.city}
            - Landmarks listed: ${property.landmarks.joinToString(", ")}
            - Approval listed: ${property.approvalType}
            
            Format your response in a very readable, neat report:
            - **Approval Assessment & RERA compliance status** (explain differences if HMDA/DTCP/GP layout applies to this location)
            - **Connectivity & Local Infrastructure rating**
            - **AI Investment Rating & Resale potential (out of 10) in 5 years**
            - **A friendly expert tip for negotiating or finalizing verification on this type of land/flat in Telangana**
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(temperature = 0.5f),
            systemInstruction = Content(parts = listOf(Part(text = "You are a senior real estate developer and document legal specialist in Hyderabad, Telangana.")))
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "Assessment failed. Please try again."
        } catch (e: Exception) {
            "Investment check failed: ${e.localizedMessage}"
        }
    }
}
