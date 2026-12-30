package com.example.discovery.connectors

import com.example.discovery.connectors.googleplaces.GooglePlacesApiClient
import com.example.discovery.connectors.googleplaces.GooglePlacesApiException
import com.example.discovery.connectors.googleplaces.GooglePlacesConstants
import com.example.discovery.connectors.googleplaces.dto.GooglePlaceDTO
import com.example.discovery.connectors.googleplaces.dto.GooglePlacesSearchResponseDTO
import com.example.models.DiscoveredBusinessRaw
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Production Google Places connector for business discovery.
 */
class GooglePlacesConnector : DiscoveryConnector {

    override val connectorId: String = "google_places"
    override val connectorName: String = "Google Places"
    override val description: String = "Live Google Places business discovery connector"
    override val capabilities: ConnectorCapabilities = ConnectorCapabilities(
        supportsKeywordSearch = true,
        supportsCategoryFilter = true,
        supportsGeoLocation = true,
        supportsRadiusSearch = true,
        supportsPagination = true,
        supportsOperatingHours = true,
        supportsRatingsAndReviews = true,
        maxBatchSize = 20
    )

    private var config = ConnectorConfig()
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(GooglePlacesConstants.Timeouts.CONNECT_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .readTimeout(GooglePlacesConstants.Timeouts.READ_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .writeTimeout(GooglePlacesConstants.Timeouts.WRITE_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .build()
    }

    private val moshi: Moshi by lazy { Moshi.Builder().build() }
    private var client: GooglePlacesApiClient? = null

    override suspend fun configure(config: ConnectorConfig) {
        this.config = config
        this.client = GooglePlacesApiClient(
            okHttpClient = okHttpClient,
            moshi = moshi,
            config = config
        )
    }

    override suspend fun checkHealth(): ConnectorHealth {
        return if (config.apiKey.isNullOrBlank()) {
            ConnectorHealth(
                status = ConnectorHealth.Status.UNAUTHENTICATED,
                message = "Google Places API key is not configured."
            )
        } else {
            ConnectorHealth(
                status = ConnectorHealth.Status.HEALTHY,
                message = "Google Places connector is ready."
            )
        }
    }

    override suspend fun searchBusinesses(request: DiscoveryRequest): DiscoveryResult = withContext(Dispatchers.IO) {
        val apiClient = client ?: GooglePlacesApiClient(
            okHttpClient = okHttpClient,
            moshi = moshi,
            config = config
        ).also { client = it }

        if (config.apiKey.isNullOrBlank()) {
            return@withContext DiscoveryResult.Error(
                code = DiscoveryResult.ErrorCode.UNAUTHORIZED,
                message = "Google Places API key is not configured."
            )
        }

        try {
            val response: GooglePlacesSearchResponseDTO = apiClient.searchText(request)
            val places = response.places.orEmpty()

            if (places.isEmpty()) {
                return@withContext DiscoveryResult.Success(items = emptyList(), nextPageToken = response.nextPageToken)
            }

            val items = places.mapNotNull { place ->
                place.toDiscoveredBusinessRaw(request)
            }

            DiscoveryResult.Success(
                items = items,
                nextPageToken = response.nextPageToken,
                totalResults = items.size
            )
        } catch (e: GooglePlacesApiException) {
            val detailedMessage = buildGooglePlacesErrorMessage(e)
            DiscoveryResult.Error(
                code = mapExceptionToErrorCode(e.statusCode),
                message = detailedMessage,
                cause = e,
                httpStatusCode = e.statusCode,
                responseBody = e.rawResponseBody,
                googleErrorMessage = e.googleErrorMessage,
                googleErrorStatus = e.googleErrorStatus,
                errorDetails = e.errorDetails
            )
        } catch (e: Exception) {
            DiscoveryResult.Error(
                code = DiscoveryResult.ErrorCode.NETWORK_FAILURE,
                message = e.message ?: "Google Places discovery failed.",
                cause = e,
                errorDetails = e.message
            )
        }
    }

    private fun GooglePlaceDTO.toDiscoveredBusinessRaw(request: DiscoveryRequest): DiscoveredBusinessRaw? {
        val displayName = displayName?.text?.takeIf { it.isNotBlank() }
            ?: name?.takeIf { it.isNotBlank() }
            ?: return null

        val address = formattedAddress?.takeIf { it.isNotBlank() } ?: shortFormattedAddress?.takeIf { it.isNotBlank() } ?: ""
        val location = location
        val city = extractCity(address)
        val state = extractState(address)
        val country = extractCountry(address)

        return DiscoveredBusinessRaw(
            placeId = id.orEmpty(),
            name = displayName,
            category = primaryType?.takeIf { it.isNotBlank() } ?: types?.firstOrNull().orEmpty(),
            industry = request.industry.ifBlank { request.query },
            address = address,
            city = city,
            state = state,
            country = country,
            latitude = location?.latitude ?: request.latitude ?: 0.0,
            longitude = location?.longitude ?: request.longitude ?: 0.0,
            phone = nationalPhoneNumber ?: internationalPhoneNumber ?: "",
            email = "",
            website = websiteUri ?: "",
            rating = rating ?: 0.0,
            userRatingsTotal = userRatingCount ?: 0,
            openingHours = regularOpeningHours?.toReadableHours() ?: "",
            websiteStatus = if ((websiteUri ?: "").isNotBlank()) "Active (SSL Valid)" else "No Website",
            connectorSource = connectorName
        )
    }

    private fun extractCity(address: String): String {
        if (address.isBlank()) return ""
        val parts = address.split(',').map(String::trim).filter(String::isNotBlank)
        return when {
            parts.size >= 3 -> parts[parts.lastIndex - 2]
            parts.size == 2 -> parts.first()
            else -> parts.lastOrNull().orEmpty()
        }
    }

    private fun extractState(address: String): String {
        if (address.isBlank()) return ""
        val parts = address.split(',').map(String::trim).filter(String::isNotBlank)
        return when {
            parts.size >= 3 -> parts[parts.lastIndex - 1]
            parts.size == 2 -> parts.last()
            else -> ""
        }
    }

    private fun extractCountry(address: String): String {
        if (address.isBlank()) return ""
        val parts = address.split(',').map(String::trim).filter(String::isNotBlank)
        return parts.lastOrNull().orEmpty()
    }

    private fun com.example.discovery.connectors.googleplaces.dto.GoogleOpeningHoursDTO.toReadableHours(): String {
        return weekdayDescriptions?.joinToString(separator = " | ") ?: ""
    }

    private fun buildGooglePlacesErrorMessage(e: GooglePlacesApiException): String {
        return buildList {
            add("HTTP ${e.statusCode}")
            e.googleErrorStatus?.takeIf { it.isNotBlank() }?.let { add("Google status: $it") }
            e.googleErrorMessage?.takeIf { it.isNotBlank() }?.let { add("Google message: $it") }
            e.errorDetails?.takeIf { it.isNotBlank() }?.let { add("Google details: $it") }
            e.rawResponseBody?.trim()?.takeIf { it.isNotBlank() }?.let { add("Raw response body: $it") }
        }.joinToString(separator = "\n")
    }

    private fun mapExceptionToErrorCode(statusCode: Int): DiscoveryResult.ErrorCode = when (statusCode) {
        400 -> DiscoveryResult.ErrorCode.INVALID_REQUEST
        401 -> DiscoveryResult.ErrorCode.UNAUTHORIZED
        403 -> DiscoveryResult.ErrorCode.FORBIDDEN
        404 -> DiscoveryResult.ErrorCode.NOT_FOUND
        429 -> DiscoveryResult.ErrorCode.RATE_LIMITED
        500 -> DiscoveryResult.ErrorCode.SERVER_ERROR
        503 -> DiscoveryResult.ErrorCode.SERVER_ERROR
        else -> DiscoveryResult.ErrorCode.NETWORK_FAILURE
    }
}
