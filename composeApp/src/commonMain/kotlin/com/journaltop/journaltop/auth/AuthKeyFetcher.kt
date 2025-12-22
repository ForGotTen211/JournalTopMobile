package com.journaltop.journaltop.auth// shared/src/commonMain/kotlin/AuthKeyFetcher.kt

import androidx.compose.ui.text.LinkAnnotation
import io.ktor.http.Url
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.utils.io.charsets.*
import io.ktor.utils.io.core.*
import kotlinx.coroutines.*


/**
 * Fetches the application key by:
 * 1. Loading the login HTML page
 * 2. Finding the auth.*.js script
 * 3. Downloading it
 * 4. Extracting the key from `AuthModel("KEY")`
 */
object AuthKeyFetcher {
    private const val LOGIN_PAGE_URL = "https://journal.top-academy.ru/en/auth/login/index"
    private const val AUTH_MODEL_PREFIX = """AuthModel(\""""
    private const val AUTH_MODEL_SUFFIX = "\""

    private val client = HttpClient() {
        install(HttpTimeout) {
            requestTimeoutMillis = 15_000
            connectTimeoutMillis = 10_000
        }
        expectSuccess = true
    }

    /**
     * Main function to fetch application key.
     */
    suspend fun fetchApplicationKey(): String {
        val html = fetchLoginPage()
        return html
        val authJsUrl = extractAuthJsUrl(html)
        val jsContent = fetchAuthJs(authJsUrl)
        return extractApplicationKeyFromJs(jsContent)
    }

    private suspend fun fetchLoginPage(): String {
        return try {
            client.get(LOGIN_PAGE_URL).body()
        } catch (e: Exception) {
            throw RuntimeException("Failed to load login page: ${e.message}", e)
        }
    }

    private fun extractAuthJsUrl(html: String): String {
        val regex = """<script[^>]*src="(/[^"]*auth[^"]*\.js)""".toRegex(RegexOption.IGNORE_CASE)
        val match = regex.find(html)
        return match?.groupValues?.get(1)
            ?: throw IllegalStateException("Auth JS script not found in login page HTML")

    }

    private suspend fun fetchAuthJs(relativePath: String): String {
        val url = Url(LOGIN_PAGE_URL).protocol.name + "://" + Url(LOGIN_PAGE_URL).host + relativePath
        return try {
            client.get(url).body()
        } catch (e: Exception) {
            throw RuntimeException("Failed to load auth JS file from $url: ${e.message}", e)
        }
    }

    private fun extractApplicationKeyFromJs(js: String): String {
        val startIndex = js.indexOf(AUTH_MODEL_PREFIX)
        if (startIndex == -1) {
            throw IllegalStateException("AuthModel(...) not found in JS file")
        }
        val keyStart = startIndex + AUTH_MODEL_PREFIX.length
        val endIndex = js.indexOf(AUTH_MODEL_SUFFIX, keyStart)
        if (endIndex == -1) {
            throw IllegalStateException("Malformed AuthModel call in JS")
        }
        val key = js.substring(keyStart, endIndex)
        if (key.length != 64) {
            throw IllegalStateException("Extracted key has unexpected length: ${key.length}")
        }
        return key
    }
}
