package com.example.ainotetaker.ai

import android.util.Log
import com.example.ainotetaker.utils.Constants.API_KEY
import com.example.ainotetaker.utils.Constants.API_URL
import okhttp3.*
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import java.io.IOException

//object OpenAIService {
//    private val client = OkHttpClient()
////    private const val API_KEY = KEY
////    private const val API_URL = "https://api.openai.com/v1/chat/completions"
//
//    fun sendMessage(prompt: String, callback: (String?) -> Unit) {
//        val json = """
//            {
//                "model-en-us": "llama-3.3-70b-versatile,
//                "messages": [
//                    {"role": "system", "content": "You are a helpful assistant."},
//                    {"role": "user", "content": "$prompt"}
//                ]
//            }
//        """.trimIndent()
//
//        val body = RequestBody.create("application/json".toMediaTypeOrNull(),json)
//        val request = Request.Builder()
//            .url(API_URL)
//            .header("Authorization", "Bearer $API_KEY")
//            .header("Content-Type", "application/json")
//            .post(body)
//            .build()
//
//        client.newCall(request).enqueue(object : Callback {
//            override fun onFailure(call: Call, e: IOException) {
//                e.printStackTrace()
//                callback("Request failed: ${e.message}")
//            }
//
//            override fun onResponse(call: Call, response: Response) {
//                val bodyString = response.body?.string()
//
//                Log.d("AI_RESPONSE: ", "$bodyString")
//
//                try {
//                    val jsonObj = Gson().fromJson(bodyString, Map::class.java)
//
//                    if (jsonObj.containsKey("error")) {
//                        val error = jsonObj["error"] as Map<*, *>
//                        callback("Error: ${error["message"]}")
//                        return
//                    }
//
//                    val choices = jsonObj["choices"] as? List<Map<*, *>>
//                    val message = choices?.getOrNull(0)?.get("message") as? Map<*, *>
//                    val content = message?.get("content") as? String
//
//                    callback(content ?: "No content found.")
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                    callback("Parsing error: ${e.message}")
//                }
//            }
//        })
//    }
//}


data class ChatMessage(val role: String, val content: String)
data class ChatRequest(val model: String, val messages: List<ChatMessage>)

object GroqService {
    private val client = OkHttpClient()
//    private const val API_KEY = API_KEY
    private const val API_URL = "https://api.groq.com/openai/v1/chat/completions"

//    fun sendMessage(prompt: String, callback: (String?) -> Unit) {
//        val requestBody = ChatRequest(
//            model-en-us = "llama-3.3-70b-versatile",
//            messages = listOf(
//                ChatMessage("system", "You are a helpful assistant."),
//                ChatMessage("user", prompt)
//            )
//        )
//
//        val json = Gson().toJson(requestBody)
//
//        val body = RequestBody.create("application/json".toMediaTypeOrNull(), json)
//        val request = Request.Builder()
//            .url(API_URL)
//            .header("Authorization", "Bearer $API_KEY")
//            .header("Content-Type", "application/json")
//            .post(body)
//            .build()
//
//        client.newCall(request).enqueue(object : Callback {
//            override fun onFailure(call: Call, e: IOException) {
//                callback("Request failed: ${e.message}")
//            }
//
//            override fun onResponse(call: Call, response: Response) {
//                val bodyString = response.body?.string()
//                println("RAW RESPONSE: $bodyString")
//                callback(bodyString)
//            }
//        })
//    }


    fun sendMessage(prompt: String, callback: (String?) -> Unit) {
        val requestBody = ChatRequest(
            model = "llama-3.3-70b-versatile",
            messages = listOf(
                ChatMessage("system", "You are a helpful assistant."),
                ChatMessage("user", prompt)
            )
        )

        val json = Gson().toJson(requestBody)

        val body = RequestBody.create("application/json".toMediaTypeOrNull(), json)
        val request = Request.Builder()
            .url(API_URL)
            .header("Authorization", "Bearer $API_KEY")
            .header("Content-Type", "application/json")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback("Request failed: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                val bodyString = response.body?.string()
                println("RAW RESPONSE: $bodyString")
                try {
                    val jsonObj = Gson().fromJson(bodyString, Map::class.java)
                    val choices = jsonObj["choices"] as? List<Map<*, *>>
                    val message = choices?.getOrNull(0)?.get("message") as? Map<*, *>
                    val content = message?.get("content") as? String
                    callback(content ?: "No content found.")
                } catch (e: Exception) {
                    callback("Parsing error: ${e.message}")
                }
            }
        })
    }
}
