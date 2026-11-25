package com.prabhu.sol.net

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** A failed request with a message that can be shown to the user as-is. */
class NetError(message: String, val code: Int = 0) : IOException(message)

object Http {
    fun enc(s: String): String = URLEncoder.encode(s, "UTF-8")

    fun form(vararg pairs: Pair<String, String>): String =
        pairs.joinToString("&") { "${enc(it.first)}=${enc(it.second)}" }

    suspend fun get(url: String, headers: Map<String, String> = emptyMap()): Pair<Int, String> =
        request("GET", url, null, null, headers)

    suspend fun post(
        url: String,
        body: String,
        contentType: String,
        headers: Map<String, String> = emptyMap(),
    ): Pair<Int, String> = request("POST", url, body, contentType, headers)

    private suspend fun request(
        method: String,
        url: String,
        body: String?,
        contentType: String?,
        headers: Map<String, String>,
    ): Pair<Int, String> = withContext(Dispatchers.IO) {
        val c = try {
            URL(url).openConnection() as HttpURLConnection
        } catch (e: Exception) {
            throw NetError("Couldn't connect. Check your internet.")
        }
        try {
            c.requestMethod = method
            c.connectTimeout = 15_000
            c.readTimeout = 45_000
            c.setRequestProperty("User-Agent", "SolGrammar-Android")
            c.setRequestProperty("Accept", "application/json")
            headers.forEach { (k, v) -> c.setRequestProperty(k, v) }
            if (body != null) {
                c.doOutput = true
                c.setRequestProperty("Content-Type", contentType ?: "application/json")
                c.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = c.responseCode
            val stream = if (code in 200..299) c.inputStream else c.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            code to text
        } catch (e: NetError) {
            throw e
        } catch (e: IOException) {
            throw NetError("Couldn't connect. Check your internet and try again.")
        } finally {
            c.disconnect()
        }
    }
}
