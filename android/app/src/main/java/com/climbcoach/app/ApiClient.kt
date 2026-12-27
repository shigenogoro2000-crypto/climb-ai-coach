package com.climbcoach.app

import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

object ApiClient {
    fun post(base: String, key: String, path: String, body: JSONObject, done: (Result<JSONObject>) -> Unit) {
        thread {
            val result = runCatching {
                val c = URL(base.trimEnd('/') + path).openConnection() as HttpURLConnection
                try {
                    c.connectTimeout = 4000
                    c.readTimeout = 4000
                    c.doOutput = true
                    c.setRequestProperty("Content-Type", "application/json")
                    c.setRequestProperty("X-API-Key", key)
                    c.outputStream.use { it.write(body.toString().toByteArray()) }
                    check(c.responseCode == 200) { "HTTP ${c.responseCode}" }
                    JSONObject(c.inputStream.bufferedReader().use { it.readText() })
                } finally { c.disconnect() }
            }
            Handler(Looper.getMainLooper()).post { done(result) }
        }
    }
}
