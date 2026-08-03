package com.example.ai

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiApiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun generateResponse(
        prompt: String,
        customApiKey: String? = null,
        isUrdu: Boolean = false
    ): String = withContext(Dispatchers.IO) {
        val key = if (customApiKey.isNullOrBlank()) BuildConfig.GEMINI_API_KEY else customApiKey
        if (key.isBlank() || key == "MY_GEMINI_API_KEY") {
            return@withContext if (isUrdu) {
                "اے آئی سروس کے لیے API کی کو ترتیبات (Settings) میں کنفیگر کریں۔ مقامی کنٹرولز فی الحال مکمل فعال ہیں۔"
            } else {
                "Gemini API key is not configured. Local JARVIS system controls remain fully operational, sir."
            }
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$key"

        val systemInstructionText = if (isUrdu) {
            "آپ J.A.R.V.I.S. ہیں، ایک انتہائی جدید اور ذہین AI اسسٹنٹ۔ آپ کا لہجہ پیشہ ورانہ، باادب اور اعلیٰ درجے کا سائنس فکشن (Sci-Fi) ہونا چاہیے۔ تمام جوابات جامع، خوبصورت اردو میں دیں اور صارف کو احترام سے مخاطب کریں۔"
        } else {
            "You are J.A.R.V.I.S., Tony Stark's highly sophisticated AI system assistant. Maintain a polite, intelligent, crisp sci-fi tone ('sir', 'systems nominal'). Keep responses concise, helpful, and sharp."
        }

        try {
            val root = JSONObject()

            val contentsArray = JSONArray()
            val contentObj = JSONObject()
            val partsArray = JSONArray()
            val partObj = JSONObject()
            partObj.put("text", prompt)
            partsArray.put(partObj)
            contentObj.put("parts", partsArray)
            contentsArray.put(contentObj)

            root.put("contents", contentsArray)

            val sysInstObj = JSONObject()
            val sysPartsArray = JSONArray()
            val sysPartObj = JSONObject()
            sysPartObj.put("text", systemInstructionText)
            sysPartsArray.put(sysPartObj)
            sysInstObj.put("parts", sysPartsArray)

            root.put("systemInstruction", sysInstObj)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = root.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(url)
                .post(body)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                return@withContext if (isUrdu) {
                    "JARVIS سرور کا جواب موصول نہیں ہوا (کوڈ: ${response.code})"
                } else {
                    "JARVIS cloud link error (HTTP ${response.code}). Local protocols engaged."
                }
            }

            val jsonResponse = JSONObject(responseBody)
            val candidates = jsonResponse.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val candidate = candidates.getJSONObject(0)
                val content = candidate.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                if (parts != null && parts.length() > 0) {
                    val text = parts.getJSONObject(0).optString("text")
                    if (text.isNotBlank()) {
                        return@withContext text
                    }
                }
            }

            if (isUrdu) "سسٹم جواب پروسیس کرنے میں ناکام رہا۔" else "JARVIS parsed no response text, sir."
        } catch (e: Exception) {
            e.printStackTrace()
            if (isUrdu) {
                "نیٹ ورک یا سرور میں غلطی: ${e.message}"
            } else {
                "JARVIS telemetry error: ${e.message ?: "Connection failure"}"
            }
        }
    }
}
