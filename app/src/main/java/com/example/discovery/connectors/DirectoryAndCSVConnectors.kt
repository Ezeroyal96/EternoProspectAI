package com.example.discovery.connectors

/**
 * Business directory connector.
 *
 * The current project does not contain a real directory API client.
 * No fabricated directory records are returned.
 */
class BusinessDirectoryConnector : DiscoveryConnector {

    override val connectorId: String = "business_directory"

    override val connectorName: String = "Business Directory"

    override val description: String =
        "Business directory and registry discovery connector."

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

        return ConnectorHealth(
            status = ConnectorHealth.Status.DISABLED,
            message = "Business directory API client is not implemented."
        )
    }

    override suspend fun searchBusinesses(
        request: DiscoveryRequest
    ): DiscoveryResult {

        return DiscoveryResult.Error(
            code = DiscoveryResult.ErrorCode.UNKNOWN,
            message = "Business directory discovery is not implemented yet."
        )
    }
}

/**
 * CSV / Excel import connector.
 *
 * The current DiscoveryRequest does not contain an import file/payload.
 * Therefore this connector does not pretend to perform an import.
 *
 * File-import functionality should have its own application boundary
 * rather than abusing the external-discovery request.
 */
class CSVImportConnector : DiscoveryConnector {

    override val connectorId: String = "csv_import"

    override val connectorName: String = "CSV / Excel Import"

    override val description: String =
        "Structured CSV and Excel prospect import connector."

    override val capabilities: ConnectorCapabilities =
        ConnectorCapabilities(
            supportsKeywordSearch = false,
            supportsCategoryFilter = false,
            supportsGeoLocation = false,
            supportsRadiusSearch = false,
            supportsPagination = false,
            supportsOperatingHours = false,
            supportsRatingsAndReviews = false,
            maxBatchSize = 1000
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
            message = "CSV import requires a file-import application boundary."
        )
    }

    override suspend fun searchBusinesses(
        request: DiscoveryRequest
    ): DiscoveryResult {

        return DiscoveryResult.Error(
            code = DiscoveryResult.ErrorCode.INVALID_REQUEST,
            message = "CSV import requires an import file and is not part of DiscoveryRequest."
        )
    }
}