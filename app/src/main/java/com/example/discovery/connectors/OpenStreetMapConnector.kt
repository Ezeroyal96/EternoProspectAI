package com.example.discovery.connectors

/**
 * OpenStreetMap discovery connector.
 *
 * No fake businesses are returned.
 * A real Overpass API client should be introduced before this connector
 * is enabled for production discovery.
 */
class OpenStreetMapConnector : DiscoveryConnector {

    override val connectorId: String = "openstreetmap"

    override val connectorName: String = "OpenStreetMap"

    override val description: String =
        "OpenStreetMap Overpass API business discovery connector."

    override val capabilities: ConnectorCapabilities =
        ConnectorCapabilities(
            supportsKeywordSearch = true,
            supportsCategoryFilter = true,
            supportsGeoLocation = true,
            supportsRadiusSearch = true,
            supportsPagination = false,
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

        return ConnectorHealth(
            status = ConnectorHealth.Status.DISABLED,
            message = "OpenStreetMap Overpass API client is not implemented."
        )
    }

    override suspend fun searchBusinesses(
        request: DiscoveryRequest
    ): DiscoveryResult {

        return DiscoveryResult.Error(
            code = DiscoveryResult.ErrorCode.UNKNOWN,
            message = "OpenStreetMap discovery is not implemented yet."
        )
    }
}