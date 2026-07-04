package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiHelper {
    private const val TAG = "GeminiHelper"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun generateNepaliDeliveryLog(productName: String, status: String, riderName: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "API Key is missing or default. Using local fallback.")
            return@withContext getLocalFallback(productName, status, riderName)
        }

        val prompt = "Write a short, realistic, and humorous order tracking update log for a product named '$productName' which is currently '$status' in Nepal. Mention local Nepali landmarks (like Kathmandu traffic, Kalanki, Koteshwor, Lalitpur, Chabahil, or Ring Road) and reference the rider named '$riderName' if assigned. Keep it to exactly 2 sentences, fun, friendly, and Nepal-centric. Do not use corporate jargon."

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        val jsonBody = JSONObject().apply {
            put("contents", org.json.JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", org.json.JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                    })
                })
            })
        }

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val body = jsonBody.toString().toRequestBody(mediaType)
        val request = Request.Builder()
            .url(url)
            .post(body)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "Unsuccessful response from Gemini: ${response.code}")
                    return@withContext getLocalFallback(productName, status, riderName)
                }
                val rawResponse = response.body?.string() ?: ""
                val jsonObject = JSONObject(rawResponse)
                val text = jsonObject.getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
                text.trim()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error generating content: ", e)
            getLocalFallback(productName, status, riderName)
        }
    }

    private fun getLocalFallback(productName: String, status: String, riderName: String): String {
        val riderPart = if (riderName.isNotBlank()) "with rider $riderName" else "with our local dispatch team"
        return when (status) {
            "Pending" -> "Order for '$productName' received. We are waiting for the seller to pack your item."
            "Confirmed" -> "The seller has confirmed your purchase of '$productName'! The package is being prepared for dispatch $riderPart."
            "Shipped" -> "Awesome! '$productName' has been dispatched. The rider is currently negotiating the busy Ring Road traffic."
            "Out for Delivery" -> "Great news! '$productName' is out for delivery $riderPart. They are close to your location, navigating Kathmandu streets!"
            "Delivered" -> "Delivered! Your product '$productName' has reached its destination safely. Enjoy your new purchase!"
            else -> "Processing your shipment of '$productName' in Kathmandu."
        }
    }
}
