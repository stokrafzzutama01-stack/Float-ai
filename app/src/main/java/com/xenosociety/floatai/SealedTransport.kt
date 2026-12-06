package com.xenosociety.floatai

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import java.util.concurrent.TimeUnit

object SealedTransport {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS).readTimeout(120, TimeUnit.SECONDS).build()

    fun post(url: String, key: String, json: String, cb: (String) -> Unit) {
        val ua = listOf("Mozilla/5.0 (Linux; Android 14)","Mozilla/5.0 (Linux; Android 13)","okhttp/4.12.0").random()
        val req = Request.Builder().url(url)
            .header("Authorization","Bearer $key").header("User-Agent", ua)
            .header("Accept","application/json")
            .post(RequestBody.create("application/json".toMediaType(), json)).build()
        client.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: java.io.IOException) = cb("ERROR: ${e.message}")
            override fun onResponse(call: Call, resp: Response) { resp.use { cb(it.body?.string().orEmpty()) } }
        })
    }
}
