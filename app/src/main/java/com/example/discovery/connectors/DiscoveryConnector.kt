package com.example.discovery.connectors

import com.example.models.DiscoveredBusinessRaw

/**
 * Runtime configuration for an external discovery connector.
 */
data class ConnectorConfig(
    val apiKey: String? = null,
    val timeoutMs: Long = 10_000L,
    val language: String = "en",
    val region: String? = null,
    val maxRetries: Int = 3,
    val baseUrl: String? = null
)

/**
 * Capabilities supported by a connector.
 */
data class ConnectorCapabilities(
    val supportsKeywordSearch: Boolean = true,
    val supportsCategoryFilter: Boolean = true,
    val supportsGeoLocation: Boolean = true,
    val supportsRadiusSearch: Boolean = true,
    val supportsPagination: Boolean = true,
    val supportsOperatingHours: Boolean = false,
    val supportsRatingsAndReviews: Boolean = false,
    val maxBatchSize: Int = 20
)

/**
 * Health status of a connector.
 */
data class ConnectorHealth(
    val status: Status,
    val latencyMs: Long? = null,
    val message: String? = null
) {
    val isHealthy: Boolean
        get() = status == Status.HEALTHY || status == Status.DEGRADED

    enum class Status {
        HEALTHY,
        DEGRADED,
        UNAUTHENTICATED,
        RATE_LIMITED,
        UNREACHABLE,
        DISABLED
    }
}

/**
 * Canonical discovery request passed to connectors.
 */
data class DiscoveryRequest(
    val query: String = "",
    val industry: String = "",
    val category: String = "",
    val city: String = "",
    val state: String = "",
    val country: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val radiusMeters: Int? = null,
    val pageToken: String? = null,
    val pageSize: Int = 20
)

/**
 * Result returned by a connector.
 */
sealed interface DiscoveryResult {

    data class Success(
        val items: List<DiscoveredBusinessRaw>,
        val nextPageToken: String? = null,
        val totalResults: Int? = null,
        val executionTimeMs: Long = 0L
    ) : DiscoveryResult

    data class Error(
        val code: ErrorCode,
        val message: String,
        val cause: Throwable? = null,
        val httpStatusCode: Int? = null,
        val responseBody: String? = null,
        val googleErrorMessage: String? = null,
        val googleErrorStatus: String? = null,
        val errorDetails: String? = null
    ) : DiscoveryResult

    data class RateLimited(
        val retryAfterSeconds: Long? = null,
        val message: String = "Rate limit exceeded."
    ) : DiscoveryResult

    enum class ErrorCode {
        UNAUTHORIZED,
        FORBIDDEN,
        NOT_FOUND,
        RATE_LIMITED,
        NETWORK_FAILURE,
        INVALID_REQUEST,
        SERVER_ERROR,
        TIMEOUT,
        UNKNOWN
    }
}

/**
 * Production interface implemented by every discovery provider.
 */
interface DiscoveryConnector {

    /**
     * Stable connector identifier.
     */
    val connectorId: String

    /**
     * Human-readable connector name.
     */
    val connectorName: String

    /**
     * Description of the connector.
     */
    val description: String

    /**
     * Connector capabilities.
     */
    val capabilities: ConnectorCapabilities

    /**
     * Apply runtime configuration.
     */
    suspend fun configure(config: ConnectorConfig)

    /**
     * Verify connectivity and authentication.
     */
    suspend fun checkHealth(): ConnectorHealth

    /**
     * Execute discovery request.
     */
    suspend fun searchBusinesses(
        request: DiscoveryRequest
    ): DiscoveryResult
}