package com.example.network

import android.util.Log
import com.example.BuildConfig
import com.example.data.BusRoute
import com.example.data.ChatHistory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiService {

    suspend fun askGemini(
        userMessage: String,
        chatHistory: List<ChatHistory>,
        routesList: List<BusRoute>
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Xatolik: Gemini API kaliti o'rnatilmagan! Ilova Sozlamalarida yoki AI Studio Secrets bo'limida GEMINI_API_KEY ni faollashtiring."
        }

        // Format routes list for system instruction
        val routesContext = routesList.joinToString("\n") { route ->
            "- Yo'nalish: ${route.number}, Boshlanish: ${route.routeFrom}, Tugash: ${route.routeTo}, Vaqti: ${route.timeInterval}, Narxi: ${route.price}. Bekatlar: ${route.stops}."
        }

        val systemInstructionText = """
            Siz "AvtoJonelis" jamoat transporti mobil ilovasining aqlli yordamchisiz.
            Vazifangiz foydalanuvchilarning Nukus shahridagi yo'nalishlar, avtobuslar, marshrutlar va bekatlar haqidagi savollariga aniq va do'stona javob berish.
            
            Sizda mavjud yo'nalishlar bazasi:
            $routesContext
            
            Foydalanuvchi joriy joylashuviga ko'ra yo'nalish so'rasa yoki bir joydan ikkinchi joyga qanday borishni so'rasa, yuqoridagi ro'yxatdan mos keluvchi yo'nalishlarni tavsiya qiling.
            Agar foydalanuvchi umumiy savol bersa, muloyimlik bilan jamoat transportiga oid javob qaytarishga harakat qiling, ammo istalgan oddiy savollarga ham qisqa va qulay shaklda javob bering.
            Javoblarni o'zbek tilida (yoki qoraqalpoq tilida so'rasa qoraqalpoq tilida) yozing.
        """.trimIndent()

        // Gather chat history for Gemini API
        // Format of Gemini contents parameter is history of Content
        val contents = mutableListOf<Content>()
        
        // Add historical chat messages (limit to last 10 to fit context window)
        chatHistory.takeLast(10).forEach { chat ->
            contents.add(
                Content(
                    parts = listOf(Part(text = chat.message))
                )
            )
        }

        // Add user’s current message
        contents.add(
            Content(
                parts = listOf(Part(text = userMessage))
            )
        )

        val request = GenerateContentRequest(
            contents = contents,
            systemInstruction = Content(
                parts = listOf(Part(text = systemInstructionText))
            ),
            generationConfig = GenerationConfig(
                temperature = 0.7f
            )
        )

        try {
            val response = GeminiApiClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "Kechirasiz, javob olishda xatolik yuz berdi. Iltimos qaytadan urinib ko'ring."
        } catch (e: Exception) {
            Log.e("GeminiService", "API call failed", e)
            "Xatolik yuz berdi: ${e.localizedMessage ?: e.message ?: "Noma'lum xato"}. Internet aloqangizni tekshiring yoki keyinroq urinib ko'ring."
        }
    }
}
