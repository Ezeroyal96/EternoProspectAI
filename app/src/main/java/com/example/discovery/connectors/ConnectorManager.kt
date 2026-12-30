package com.example.discovery.connectors

import kotlinx.coroutines.runBlocking

/**
 * Coordinates all discovery connectors.
 *
 * Responsibilities:
 * - Register connectors
 * - Locate connectors
 * - Configure connectors
 * - Check connector health
 * - Execute discovery requests
 *
 * This class does not:
 * - Call external APIs directly
 * - Persist businesses
 * - Perform AI analysis
 * - Score opportunities
 * - Deduplicate businesses
 */
class ConnectorManager {

    private val connectorsMap =
        linkedMapOf<String, DiscoveryConnector>()

    init {
        registerDefaultConnectors()
        configureGooglePlacesConnector()
    }

    private fun registerDefaultConnectors() {
        registerConnector(GooglePlacesConnector())
        registerConnector(BingMapsConnector())
        registerConnector(OpenStreetMapConnector())
        registerConnector(BusinessDirectoryConnector())
        registerConnector(CSVImportConnector())
    }

    private fun configureGooglePlacesConnector() {
        val googlePlacesKey = resolveGooglePlacesApiKey()
        if (googlePlacesKey.isNotBlank()) {
            val connector = getConnector("google_places") as? GooglePlacesConnector
            if (connector != null) {
                runBlocking {
                    connector.configure(
                        ConnectorConfig(apiKey = googlePlacesKey)
                    )
                }
            }
        }
    }

    private fun resolveGooglePlacesApiKey(): String {
        val fromBuildConfig = try {
            com.example.BuildConfig.GOOGLE_PLACES_API_KEY
        } catch (e: Throwable) {
            ""
        }

        val fromEnv = System.getenv("GOOGLE_PLACES_API_KEY").orEmpty()
        val fromProperty = System.getProperty("GOOGLE_PLACES_API_KEY").orEmpty()

        return fromEnv.ifBlank { fromProperty.ifBlank { fromBuildConfig } }
    }

    fun registerConnector(connector: DiscoveryConnector) {
        connectorsMap[connector.connectorId] = connector
    }

    fun unregisterConnector(
        connectorId: String
    ): DiscoveryConnector? {
        return connectorsMap.remove(connectorId)
    }

    fun getConnector(
        connectorId: String
    ): DiscoveryConnector? {
        return connectorsMap[connectorId]
    }

    fun getConnectorByName(
        name: String
    ): DiscoveryConnector? {
        return connectorsMap.values.firstOrNull {
            it.connectorName.equals(name, ignoreCase = true) ||
                it.connectorId.equals(name, ignoreCase = true)
        }
    }

    fun getAllConnectors(): List<DiscoveryConnector> {
        return connectorsMap.values.toList()
    }

    suspend fun configureConnector(
        connectorId: String,
        config: ConnectorConfig
    ): Boolean {

        val connector = getConnector(connectorId)
            ?: return false

        connector.configure(config)

        return true
    }

    suspend fun configureAll(
        config: ConnectorConfig
    ) {
        connectorsMap.values.forEach { connector ->
            connector.configure(config)
        }
    }

    suspend fun checkHealth(
        connectorId: String
    ): ConnectorHealth {

        val connector = getConnector(connectorId)

        return if (connector != null) {
            try {
                connector.checkHealth()
            } catch (e: Exception) {
                ConnectorHealth(
                    status = ConnectorHealth.Status.UNREACHABLE,
                    message =
                        e.message
                            ?: "Connector health check failed."
                )
            }
        } else {
            ConnectorHealth(
                status = ConnectorHealth.Status.UNREACHABLE,
                message = "Connector not found: $connectorId"
            )
        }
    }

    suspend fun checkAllHealth():
        Map<String, ConnectorHealth> {

        return connectorsMap.mapValues { (_, connector) ->

            try {
                connector.checkHealth()
            } catch (e: Exception) {
                ConnectorHealth(
                    status = ConnectorHealth.Status.UNREACHABLE,
                    message =
                        e.message
                            ?: "Connector health check failed."
                )
            }
        }
    }

    /**
     * Primary discovery execution method.
     *
     * This name is retained because the existing
     * DiscoveryRepository uses executeDiscovery().
     */
    suspend fun executeDiscovery(
        request: DiscoveryRequest,
        connectorId: String? = null
    ): DiscoveryResult {

        val connector = when {

            !connectorId.isNullOrBlank() ->
                getConnector(connectorId)
                    ?: getConnectorByName(connectorId)

            else ->
                getConnector("google_places")
                    ?: connectorsMap.values.firstOrNull()
        }

        if (connector == null) {
            return DiscoveryResult.Error(
                code = DiscoveryResult.ErrorCode.NOT_FOUND,
                message = "No discovery connector is available."
            )
        }

        return try {

            connector.searchBusinesses(request)

        } catch (e: Exception) {

            DiscoveryResult.Error(
                code = DiscoveryResult.ErrorCode.UNKNOWN,
                message =
                    e.message
                        ?: "Discovery execution failed.",
                cause = e
            )
        }
    }

    /**
     * Compatibility alias for callers using executeSearch().
     */
    suspend fun executeSearch(
        request: DiscoveryRequest,
        connectorId: String? = null
    ): DiscoveryResult {
        return executeDiscovery(
            request = request,
            connectorId = connectorId
        )
    }

    suspend fun executeAggregatedSearch(
        request: DiscoveryRequest,
        connectorIds: Set<String> =
            setOf("google_places")
    ): DiscoveryResult {

        if (connectorIds.isEmpty()) {
            return DiscoveryResult.Error(
                code = DiscoveryResult.ErrorCode.INVALID_REQUEST,
                message =
                    "No connectors were selected for aggregated discovery."
            )
        }

        val businesses =
            mutableListOf<com.example.models.DiscoveredBusinessRaw>()

        val errors = mutableListOf<String>()

        var rateLimited = false

        connectorIds.forEach { connectorId ->

            val connector = getConnector(connectorId)

            if (connector == null) {
                errors +=
                    "Connector not found: $connectorId"

                return@forEach
            }

            try {

                when (
                    val result =
                        connector.searchBusinesses(request)
                ) {

                    is DiscoveryResult.Success -> {
                        businesses += result.items
                    }

                    is DiscoveryResult.Error -> {
                        errors +=
                            "${connector.connectorName}: ${result.message}"
                    }

                    is DiscoveryResult.RateLimited -> {
                        rateLimited = true

                        errors +=
                            "${connector.connectorName}: ${result.message}"
                    }
                }

            } catch (e: Exception) {

                errors +=
                    "${connector.connectorName}: ${
                        e.message ?: "Unknown error"
                    }"
            }
        }

        if (businesses.isNotEmpty()) {
            return DiscoveryResult.Success(
                items = businesses,
                totalResults = businesses.size
            )
        }

        if (rateLimited) {
            return DiscoveryResult.RateLimited(
                message = errors.joinToString("; ")
            )
        }

        return DiscoveryResult.Error(
            code = DiscoveryResult.ErrorCode.UNKNOWN,
            message =
                if (errors.isEmpty()) {
                    "No businesses were discovered."
                } else {
                    errors.joinToString("; ")
                }
        )
    }
}