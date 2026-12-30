package com.example.discovery.connectors.googleplaces

import com.example.discovery.connectors.ConnectorConfig
import com.example.discovery.connectors.DiscoveryRequest
import com.example.discovery.connectors.googleplaces.dto.*
import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.Headers
import okio.Buffer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.zip.GZIPInputStream

/**
 * Custom IOException subclass representing HTTP error responses returned by Google Places API.
 * Preserves HTTP status code and raw response body payload for upstream error mapping.
 */
class GooglePlacesApiException(
    val statusCode: Int,
    val rawResponseBody: String?,
    message: String,
    cause: Throwable? = null,
    val googleErrorMessage: String? = null,
    val googleErrorStatus: String? = null,
    val errorDetails: String? = null,
    val responseHeaders: Map<String, List<String>>? = null,
    val contentType: String? = null
) : IOException(message, cause)

/**
 * Low-level HTTP client encapsulating REST communication with the Google Places API (New).
 *
 * Responsibilities:
 * - Request payload construction (headers, field masks, JSON body payload)
 * - OkHttp network execution on Dispatchers.IO
 * - Exponential backoff retries for 5xx server errors and transient I/O failures
 * - Moshi JSON parsing into DTO objects
 * - Strict resource management (automatic response body closing via `.use {}`)
 * - Coroutine cancellation awareness
 */
class GooglePlacesApiClient(
    private val okHttpClient: OkHttpClient,
    private val moshi: Moshi,
    private val config: ConnectorConfig
) {

    companion object {
        private const val TAG = "GooglePlacesApiClient"
    }

    private val searchRequestAdapter = moshi.adapter(GooglePlacesSearchRequestDTO::class.java)
    private val searchResponseAdapter = moshi.adapter(GooglePlacesSearchResponseDTO::class.java)
    private val placeDetailsAdapter = moshi.adapter(GooglePlaceDTO::class.java)

    /**
     * Executes Text Search query (`POST /v1/places:searchText`).
     */
    suspend fun searchText(request: DiscoveryRequest): GooglePlacesSearchResponseDTO {
        val validatedRequest = buildValidatedRequest(request)
        val httpRequest = buildTextSearchHttpRequest(validatedRequest, request)
        return executeWithRetry(httpRequest) { json ->
            searchResponseAdapter.fromJson(json)
                ?: throw IOException("Failed to parse GooglePlacesSearchResponseDTO from JSON payload")
        }
    }

    /**
     * Executes Place Details lookup (`GET /v1/places/{placeId}`).
     */
    suspend fun getPlaceDetails(placeId: String): GooglePlaceDTO {
        require(placeId.isNotBlank()) { "Place ID must not be blank" }
        val httpRequest = buildPlaceDetailsHttpRequest(placeId)
        return executeWithRetry(httpRequest) { json ->
            placeDetailsAdapter.fromJson(json)
                ?: throw IOException("Failed to parse GooglePlaceDTO from JSON payload")
        }
    }

    // ============================================================================
    // Private Helper Methods (Separated Responsibilities)
    // ============================================================================

    private fun buildTextSearchHttpRequest(
        payload: GooglePlacesSearchRequestDTO,
        discoveryRequest: DiscoveryRequest
    ): Request {
        val pageSize = discoveryRequest.pageSize.coerceAtMost(GooglePlacesConstants.Defaults.DEFAULT_MAX_PAGE_SIZE)
        val validatedPayload = payload.copy(
            languageCode = payload.languageCode
                ?.takeIf { it.isNotBlank() }
                ?: config.language
                    ?.takeIf { it.isNotBlank() }
                    ?: GooglePlacesConstants.Defaults.DEFAULT_LANGUAGE_CODE,
            pageSize = pageSize,
            pageToken = discoveryRequest.pageToken?.takeIf { it.isNotBlank() }
        )

        val jsonBody = buildJsonBody(validatedPayload)
        val mediaType = GooglePlacesConstants.Headers.JSON_MIME_TYPE.toMediaType()
        val requestBody = jsonBody.toRequestBody(mediaType)

        Log.d(TAG, "Text Query: ${validatedPayload.textQuery}")
        Log.d(TAG, "Country: ${discoveryRequest.country}")
        Log.d(TAG, "State: ${discoveryRequest.state}")
        Log.d(TAG, "City: ${discoveryRequest.city}")
        Log.d(TAG, "Latitude: ${discoveryRequest.latitude}")
        Log.d(TAG, "Longitude: ${discoveryRequest.longitude}")
        Log.d(TAG, "Radius: ${discoveryRequest.radiusMeters}")
        Log.d(TAG, "Using LocationRestriction: ${validatedPayload.locationRestriction != null}")

        return Request.Builder()
            .url(config.baseUrl?.ifBlank { null } ?: GooglePlacesConstants.Endpoints.FULL_TEXT_SEARCH_URL)
            .headers(buildHeaders(fieldMask = GooglePlacesConstants.FieldMasks.TEXT_SEARCH_DEFAULT))
            .post(requestBody)
            .build()
    }

    private fun buildPlaceDetailsHttpRequest(placeId: String): Request {
        val baseUrlStr = config.baseUrl?.ifBlank { null } ?: GooglePlacesConstants.Endpoints.BASE_URL
        val url = "$baseUrlStr${GooglePlacesConstants.Endpoints.PLACE_DETAILS_PATH_PREFIX}$placeId"

        return Request.Builder()
            .url(url)
            .headers(buildHeaders(fieldMask = GooglePlacesConstants.FieldMasks.PLACE_DETAILS_DEFAULT))
            .get()
            .build()
    }

    private fun buildHeaders(fieldMask: String): Headers {
        val apiKeyVal = config.apiKey.orEmpty()
        return Headers.Builder()
            .add(GooglePlacesConstants.Headers.API_KEY, apiKeyVal)
            .add(GooglePlacesConstants.Headers.FIELD_MASK, fieldMask)
            .add(GooglePlacesConstants.Headers.CONTENT_TYPE, GooglePlacesConstants.Headers.JSON_MIME_TYPE)
            .add(GooglePlacesConstants.Headers.ACCEPT, GooglePlacesConstants.Headers.JSON_MIME_TYPE)
            .build()
    }

    fun buildValidatedRequest(req: DiscoveryRequest): GooglePlacesSearchRequestDTO {
        val locationRestriction = buildLocationRestrictionDto(req)
        val textQuery = buildTextQueryString(req)

        val requestPayload = GooglePlacesSearchRequestDTO(
            textQuery = textQuery,
            languageCode = config.language.ifBlank { GooglePlacesConstants.Defaults.DEFAULT_LANGUAGE_CODE },
            pageSize = req.pageSize.coerceAtMost(GooglePlacesConstants.Defaults.DEFAULT_MAX_PAGE_SIZE),
            pageToken = req.pageToken?.takeIf { it.isNotBlank() },
            locationRestriction = locationRestriction,
            locationBias = null
        )

        require(requestPayload.textQuery.isNotBlank()) { "Google Places text query is blank." }
        if (locationRestriction == null) {
            val locationParts = listOf(req.city, req.state, req.country).filter { it.isNotBlank() }
            require(req.query.isNotBlank() || req.industry.isNotBlank() || req.category.isNotBlank() || locationParts.isNotEmpty()) {
                "A valid location or text query is required for global Google Places discovery."
            }
        }

        return requestPayload
    }

    private fun buildTextQueryString(req: DiscoveryRequest): String {
        val baseQuery = when {
            req.query.isNotBlank() -> req.query.trim()
            req.industry.isNotBlank() -> req.industry.trim()
            req.category.isNotBlank() -> req.category.trim()
            else -> "Businesses"
        }

        val hasCoordinates = req.latitude != null && req.longitude != null
        if (hasCoordinates) {
            return baseQuery
        }

        val locationSuffix = buildLocationSuffix(req)
        return if (locationSuffix.isNotBlank()) {
            "$baseQuery in $locationSuffix"
        } else {
            baseQuery
        }
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun buildLocationSuffix(req: DiscoveryRequest): String {
        val locationParts = mutableListOf<String>()
        if (req.city.isNotBlank()) locationParts += req.city.trim()
        if (req.state.isNotBlank()) locationParts += req.state.trim()
        if (req.country.isNotBlank()) locationParts += req.country.trim()
        return locationParts.joinToString(", ")
    }

    private fun buildLocationRestrictionDto(req: DiscoveryRequest): LocationRestrictionDTO? {
        val lat = req.latitude ?: return null
        val lng = req.longitude ?: return null
        val radius = req.radiusMeters?.toDouble() ?: GooglePlacesConstants.Defaults.DEFAULT_SEARCH_RADIUS_METERS.toDouble()

        return LocationRestrictionDTO(
            circle = CircleDTO(
                center = GoogleLatLngDTO(latitude = lat, longitude = lng),
                radius = radius
            )
        )
    }

    private fun buildJsonBody(requestPayload: GooglePlacesSearchRequestDTO): String {
        val payload = linkedMapOf<String, Any?>()
        payload["textQuery"] = requestPayload.textQuery.takeIf { it.isNotBlank() }
        requestPayload.languageCode?.takeIf { it.isNotBlank() }?.let { payload["languageCode"] = it }
        requestPayload.regionCode?.takeIf { it.isNotBlank() }?.let { payload["regionCode"] = it }
        requestPayload.pageSize?.takeIf { it > 0 }?.let { payload["pageSize"] = it }
        requestPayload.pageToken?.takeIf { it.isNotBlank() }?.let { payload["pageToken"] = it }
        requestPayload.locationBias?.let { payload["locationBias"] = it }
        requestPayload.locationRestriction?.let { payload["locationRestriction"] = it }
        requestPayload.minRating?.let { payload["minRating"] = it }
        requestPayload.openNow?.let { payload["openNow"] = it }
        requestPayload.priceLevels?.takeIf { it.isNotEmpty() }?.let { payload["priceLevels"] = it }
        requestPayload.strictTypeFiltering?.let { payload["strictTypeFiltering"] = it }
        requestPayload.includedType?.takeIf { it.isNotBlank() }?.let { payload["includedType"] = it }

        val mapAdapter = moshi.adapter<Map<String, Any?>>(Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java))
        return mapAdapter.toJson(payload.filterValues { value ->
            when (value) {
                null -> false
                is String -> value.isNotBlank()
                is List<*> -> value.isNotEmpty()
                is Boolean -> true
                is Number -> true
                else -> true
            }
        })
    }

    private fun readResponseBody(body: okhttp3.ResponseBody?, contentEncoding: String?): String {
        if (body == null) return ""

        val bytes = body.bytes()
        if (bytes.isEmpty()) return ""

        return if (contentEncoding.equals("gzip", ignoreCase = true)) {
            GZIPInputStream(bytes.inputStream()).bufferedReader(Charsets.UTF_8).use { it.readText() }
        } else {
            bytes.toString(Charsets.UTF_8)
        }
    }

    private fun parseGooglePlacesError(responseBody: String): Triple<String?, String?, String?> {
        if (responseBody.isBlank()) return Triple(null, null, null)

        return try {
            val adapter = moshi.adapter(Map::class.java)
            val payload = adapter.fromJson(responseBody) as? Map<*, *>
            val error = payload?.get("error") as? Map<*, *>
            val message = error?.get("message") as? String
            val status = error?.get("status") as? String
            val details = error?.get("details")
            val detailsText = when (details) {
                is List<*> -> details.joinToString(separator = "; ") { it.toString() }
                is Map<*, *> -> details.toString()
                null -> null
                else -> details.toString()
            }
            Triple(message, status, detailsText)
        } catch (_: Exception) {
            Triple(null, null, null)
        }
    }

    private suspend fun <T> executeWithRetry(
        request: Request,
        parseBlock: (String) -> T
    ): T = withContext(Dispatchers.IO) {
        var attempt = 0
        var currentDelayMs = GooglePlacesConstants.RetryPolicy.INITIAL_RETRY_DELAY_MS
        val maxAttempts = GooglePlacesConstants.RetryPolicy.MAX_RETRY_ATTEMPTS

        while (true) {
            currentCoroutineContext().ensureActive()
            attempt++

            // Log request details (URL, headers, body)
            try {
                val reqUrl = request.url.toString()
                val reqHeaders = request.headers.toMultimap()
                val reqBody = request.body
                val reqBodyStr = try {
                    if (reqBody != null) {
                        val buffer = Buffer()
                        reqBody.writeTo(buffer)
                        buffer.readUtf8()
                    } else {
                        ""
                    }
                } catch (ex: Exception) {
                    "<unavailable: ${ex.message}>"
                }

                Log.d(TAG, "GooglePlaces HTTP request: url=$reqUrl")
                Log.d(TAG, "GooglePlaces request headers: $reqHeaders")
                Log.d(TAG, "GooglePlaces request body: $reqBodyStr")
            } catch (_: Exception) {
            }

            try {
                val response = okHttpClient.newCall(request).execute()
                response.use { resp ->
                    val responseCode = resp.code
                    val responseHeaders = resp.headers.toMultimap()
                    val body = resp.body
                    val contentType = body?.contentType()?.toString() ?: resp.header("Content-Type")
                    val contentEncoding = resp.header("Content-Encoding")
                    val contentLength = resp.header("Content-Length")
                    val responseBody = readResponseBody(body, contentEncoding)

                    // Log response details before any parsing
                    try {
                        Log.d(TAG, "GooglePlaces HTTP response code: $responseCode")
                        Log.d(TAG, "GooglePlaces response headers: $responseHeaders")
                        Log.d(TAG, "GooglePlaces Content-Type: $contentType")
                        Log.d(TAG, "GooglePlaces Content-Encoding: $contentEncoding")
                        Log.d(TAG, "GooglePlaces Content-Length: $contentLength")
                        Log.d(TAG, "GooglePlaces raw body: $responseBody")
                    } catch (_: Exception) {
                    }

                    // Transient 5xx server errors trigger retries
                    if (responseCode in 500..599 && attempt < maxAttempts) {
                        // Will loop to retry
                    } else {
                        if (responseCode != 200) {
                            val errorInfo = parseGooglePlacesError(responseBody)
                            throw GooglePlacesApiException(
                                statusCode = responseCode,
                                rawResponseBody = responseBody,
                                message = responseBody.ifBlank { "HTTP $responseCode" },
                                googleErrorMessage = errorInfo.first,
                                googleErrorStatus = errorInfo.second,
                                errorDetails = errorInfo.third,
                                responseHeaders = responseHeaders,
                                contentType = contentType
                            )
                        }

                        // responseCode == 200: give the raw body to the caller parsing block
                        try {
                            return@withContext parseBlock(responseBody)
                        } catch (ex: Exception) {
                            throw GooglePlacesApiException(
                                statusCode = responseCode,
                                rawResponseBody = responseBody,
                                message = "Failed to parse Google Places response JSON (HTTP $responseCode): ${ex.message}",
                                cause = ex,
                                responseHeaders = responseHeaders,
                                contentType = contentType
                            )
                        }
                    }
                }
            } catch (e: IOException) {
                if (e is GooglePlacesApiException) {
                    throw e
                }
                if (attempt >= maxAttempts) {
                    throw e
                }
            }

            delay(currentDelayMs)
            currentDelayMs = (currentDelayMs * GooglePlacesConstants.RetryPolicy.BACKOFF_MULTIPLIER).toLong()
        }

        throw IOException("Google Places API request failed after $maxAttempts retry attempts")
    }
}
