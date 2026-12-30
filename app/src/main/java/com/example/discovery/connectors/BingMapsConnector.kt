package com.example.discovery.connectors

/**
 * Bing Maps discovery connector.
 *
 * The project currently contains no Bing Maps API client.
 * Therefore this connector deliberately does not generate fake businesses.
 *
 * A real Bing Maps API client can be attached later without changing
 * the DiscoveryConnector contract.
 */
class BingMapsConnector : DiscoveryConnector {

    override val connectorId: String = "bing_maps"

    override val connectorName: String = "Bing Maps"

    override val description: String =
        "Microsoft Bing Maps business discovery connector."

    override val capabilities: ConnectorCapabilities =
        ConnectorCapabilities(
            supportsKeywordSearch = true,
            supportsCategoryFilter = true,
            supportsGeoLocation = true,
            supportsRadiusSearch = true,
            supportsPagination = true,
            supportsOperatingHours = false,
            supportsRatingsAndReviews = false,
            maxBatchSize = 20
        )

    private var config = ConnectorConfig()

    override suspend fun configure(
        config: ConnectorConfig
    ) {
        this.config = config
    }

    override suspend fun checkHealth(): ConnectorHealth {

        return if (config.apiKey.isNullOrBlank()) {

            ConnectorHealth(
                status = ConnectorHealth.Status.UNAUTHENTICATED,
                message = "Bing Maps API key is not configured."
            )

        } else {

            ConnectorHealth(
                status = ConnectorHealth.Status.DISABLED,
                message = "Bing Maps API client is not implemented."
            )
        }
    }

    override suspend fun searchBusinesses(
        request: DiscoveryRequest
    ): DiscoveryResult {

        return DiscoveryResult.Error(
            code = DiscoveryResult.ErrorCode.UNKNOWN,
            message = "Bing Maps discovery is not implemented yet."
        )
    }
}