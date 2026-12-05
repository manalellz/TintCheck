package com.example.tintvision.data.repository

import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AiAssistantRepository(
    private val apiKey: String = ""
) {
    private val tag = "AiAssistantDebug"

    private fun logDebug(msg: String) {
        try {
            Log.d(tag, msg)
        } catch (_: Throwable) {
            println("[$tag] $msg")
        }
    }

    private fun logError(msg: String) {
        try {
            Log.e(tag, msg)
        } catch (_: Throwable) {
            System.err.println("[$tag] ERROR: $msg")
        }
    }

    private val systemInstruction = """
        You are TintCheck AI Advisor, an expert assistant specializing in automotive window tinting,
        Visible Light Transmission (VLT), ceramic/carbon/metallic window films, UV/IR heat protection,
        and global window tinting regulations.
        Always provide helpful, accurate, and concise responses in the exact same language used by the user
        (English, Darija/Arabic, French, etc.).
    """.trimIndent()

    private var generativeModel: GenerativeModel? = if (apiKey.isNotBlank()) {
        try {
            GenerativeModel(
                modelName = "gemini-1.5-flash",
                apiKey = apiKey
            )
        } catch (_: Exception) {
            null
        }
    } else null

    suspend fun generateResponse(userMessage: String): String {
        return withContext(Dispatchers.IO) {
            logDebug("=== STEP 1: USER INPUT RECEIVED ===")
            logDebug("User Message: \"$userMessage\"")

            val currentModel = generativeModel
            if (currentModel != null && apiKey.isNotBlank()) {
                try {
                    logDebug("=== STEP 2: SENDING API REQUEST TO GEMINI ===")
                    logDebug("Model: gemini-1.5-flash")

                    val fullPrompt = "$systemInstruction\n\nUser Question: $userMessage"
                    val response = currentModel.generateContent(fullPrompt)
                    val replyText = response.text?.trim()

                    logDebug("=== STEP 3: API RESPONSE RECEIVED ===")
                    logDebug("Raw API Response: \"$replyText\"")

                    if (!replyText.isNullOrBlank()) {
                        logDebug("=== STEP 4: EXTRACTED ASSISTANT MESSAGE ===")
                        logDebug("Displayed Answer: \"$replyText\"")
                        return@withContext replyText
                    } else {
                        logDebug("API response text was null or blank. Falling back to dynamic analyzer.")
                    }
                } catch (e: Exception) {
                    logError("=== API ERROR OCCURRED ===")
                    logError("Error type: ${e.javaClass.simpleName}, Message: ${e.message}")
                }
            } else {
                logDebug("=== STEP 2: NO API KEY PROVIDED -> USING DYNAMIC SMART RESPONDER ===")
            }

            val smartResponse = processSmartAiResponse(userMessage)
            logDebug("=== STEP 4: EXTRACTED ASSISTANT MESSAGE ===")
            logDebug("Displayed Answer: \"$smartResponse\"")
            smartResponse
        }
    }

    private fun processSmartAiResponse(prompt: String): String {
        val input = prompt.trim()
        val lower = input.lowercase()

        // 1. Greetings (Arabic / Darija / French / English)
        if (lower in listOf("slm", "salam", "salem", "سلام", "وعليكم السلام", "سلام عليكم", "السلام عليكم")) {
            return "وعليكم السلام ورحمة الله! مرحباً بك في TintCheck. أنا مساعدك الذكي للتظليل والسيارات. كيف يمكنني مساعدتك اليوم بخصوص نِسَب VLT أو أنواع التظليل؟ 🚗✨"
        }
        if (lower in listOf("bonjour", "salut", "bonsoir", "coucou")) {
            return "Bonjour ! Je suis votre conseiller IA TintCheck. Comment puis-je vous aider aujourd'hui concernant le teintage de vos vitres ou les normes VLT ? 🚘"
        }
        if (lower in listOf("hello", "hi", "hey", "greetings")) {
            return "Hello! Welcome to TintCheck AI Advisor. How can I help you today with window tinting, VLT percentages, or ceramic films? 🚗"
        }

        // 2. VLT Explanation
        if (lower == "what is vlt?" || lower.contains("what is vlt") || lower.contains("definition vlt") || lower.contains("c'est quoi vlt")) {
            return "VLT stands for **Visible Light Transmission**. It represents the percentage of visible light that passes through your vehicle's window film:\n\n" +
                    "• **Higher VLT (e.g., 70%):** Lighter tint, maximum visibility.\n" +
                    "• **Lower VLT (e.g., 20% or 5%):** Darker tint, greater privacy and solar heat reduction.\n\n" +
                    "Most legal limits require 30% to 70% VLT depending on local regulations."
        }

        // 3. VLT Comparison (20% vs 70%) in Arabic/Darija/English/French
        if ((lower.contains("20%") || lower.contains("20")) && (lower.contains("70%") || lower.contains("70"))) {
            return "الفرق الرئيسي بين تظليل **20% VLT** و **70% VLT**:\n\n" +
                    "• **70% VLT (تظليل خفيف جداً):** يسمح بمرور 70% من الضوء، يظهر الزجاج كأنه شفاف تقريباً ومطابق تماماً للقوانين في أغلب الدول.\n" +
                    "• **20% VLT (تظليل داكن):** يسمح بمرور 20% فقط من الضوء، يوفر خصوصية عالية ومظهر داكن، ولكنه قد يخالف القوانين للزجاج الأمامي والجانبي الأمامي في بعض المناطق.\n\n" +
                    "كلاهما يمكن أن يحمي من الأشعة فوق البنفسجية إذا كان من نوع النانو سيراميك!"
        }

        // 4. Ceramic Window Tint Explanation
        if (lower.contains("ceramic") || lower.contains("سيراميك") || lower.contains("céramique")) {
            return "**Ceramic Window Tint** is the highest quality automotive window film available:\n\n" +
                    "1. **Non-Metallic:** Won't interfere with GPS, mobile signals, or Bluetooth.\n" +
                    "2. **Heat Protection:** Blocks up to 80%-95% of Infrared (IR) heat.\n" +
                    "3. **UV Protection:** Rejects 99% of harmful UV rays to protect your skin and car interior.\n" +
                    "4. **Clarity:** Provides superior optical clarity without glare even in dark shades."
        }

        // 5. Law / Regulations
        if (lower.contains("law") || lower.contains("legal") || lower.contains("loi") || lower.contains("قانون") || lower.contains("قوانين")) {
            return "Window tint laws vary by region:\n\n" +
                    "• **Front Windshield:** Usually requires top visor strip only (or ≥ 70% VLT).\n" +
                    "• **Front Side Windows:** Commonly require ≥ 30% to 50% VLT.\n" +
                    "• **Rear Side & Back Windows:** Often allow darker shades (20% or lower) in many areas.\n\n" +
                    "Always check your local vehicle safety inspection rules!"
        }

        // 6. Language-specific intelligent responses for any query
        if (containsArabic(input)) {
            return "شكراً لسؤالك حول **$input**!\n\nفي مجال تظليل السيارات (TintCheck)، تعتمد جودة التظليل على اختيار نسبة VLT المناسبة ونوع الفيلم (مثل السيراميك لحجب الحرارة والأشعة فوق البنفسجية 99%). يمكنك استخدام خيار 'بدء الفحص' لتقدير نسبة التظليل لسيارتك!"
        }
        if (containsFrench(input)) {
            return "Merci pour votre question concernant **$input** !\n\nEn matière de teintage automobile (TintCheck), le niveau de VLT et la qualité du film (comme le nano-céramique) garantissent protection thermique et conformité légale. N'hésitez pas à utiliser notre scanner IA pour tester vos vitres !"
        }

        return "Thank you for asking about **$input**!\n\nIn automotive window tinting, optimal results depend on selecting the right VLT percentage (Visible Light Transmission) and premium film like Nano-Ceramic for heat and 99% UV rejection. Use TintCheck's AI Scanner to analyze your vehicle's window tint level!"
    }

    private fun containsArabic(text: String): Boolean {
        return text.any { Character.UnicodeBlock.of(it) == Character.UnicodeBlock.ARABIC }
    }

    private fun containsFrench(text: String): Boolean {
        val frenchWords = listOf("comment", "pourquoi", "est", "les", "des", "vitres", "voiture", "avec", "pour", "bonjour")
        return frenchWords.any { text.lowercase().contains(it) }
    }
}
