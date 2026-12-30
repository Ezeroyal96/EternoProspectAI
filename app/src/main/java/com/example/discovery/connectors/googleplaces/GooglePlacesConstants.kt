package com.example.discovery.connectors.googleplaces

/**
 * Single source of truth for all Google Places API (New) constants, endpoint routes,
 * HTTP header definitions, field masks, HTTP status codes, and default configuration thresholds.
 *
 * All values target the Google Places API v1 (REST) specification.
 * This object is completely stateless, immutable, and thread-safe.
 */
object GooglePlacesConstants {

    /**
     * Base network definitions and endpoint URIs for Google Places API v1.
     */
    object Endpoints {
        /** Protocol and domain for the Google Places API (New). */
        const val BASE_URL = "https://places.googleapis.com"

        /** API version prefix. */
        const val API_VERSION = "v1"

        /** Relative path for Text Search (New). */
        const val TEXT_SEARCH_PATH = "/v1/places:searchText"

        /** Relative path for Nearby Search (New). */
        const val NEARBY_SEARCH_PATH = "/v1/places:searchNearby"

        /** Relative path prefix for Place Details (New). Requires place ID suffix. */
        const val PLACE_DETAILS_PATH_PREFIX = "/v1/places/"

        /** Full URL for Text Search (New). */
        const val FULL_TEXT_SEARCH_URL = "$BASE_URL$TEXT_SEARCH_PATH"

        /** Full URL for Nearby Search (New). */
        const val FULL_NEARBY_SEARCH_URL = "$BASE_URL$NEARBY_SEARCH_PATH"
    }

    /**
     * Custom and standard HTTP header keys required by Google Places API (New).
     */
    object Headers {
        /** Mandatory header for authenticating with Google Cloud API key. */
        const val API_KEY = "X-Goog-Api-Key"

        /**
         * Mandatory header specifying which response fields should be returned by Google.
         * Crucial for cost optimization and payload reduction.
         */
        const val FIELD_MASK = "X-Goog-FieldMask"

        /** Standard HTTP Content-Type header name. */
        const val CONTENT_TYPE = "Content-Type"

        /** Standard HTTP Accept header name. */
        const val ACCEPT = "Accept"

        /** Value for JSON MIME type headers. */
        const val JSON_MIME_TYPE = "application/json"
    }

    /**
     * Compression HTTP header keys and MIME format values.
     */
    object Compression {
        /** Standard HTTP Accept-Encoding header name. */
        const val HEADER_ACCEPT_ENCODING = "Accept-Encoding"

        /** Standard gzip compression encoding identifier. */
        const val GZIP = "gzip"
    }

    /**
     * HTTP Status Codes relevant to API call validation and error mapping.
     */
    object HttpStatus {
        const val BAD_REQUEST = 400
        const val UNAUTHORIZED = 401
        const val FORBIDDEN = 403
        const val NOT_FOUND = 404
        const val REQUEST_TIMEOUT = 408
        const val CONFLICT = 409
        const val TOO_MANY_REQUESTS = 429
        const val INTERNAL_SERVER_ERROR = 500
        const val SERVICE_UNAVAILABLE = 503
    }

    /**
     * Network request and socket timeout thresholds.
     */
    object Timeouts {
        /** Maximum time in milliseconds allowed to establish HTTP connection. */
        const val CONNECT_TIMEOUT_MS = 10_000L

        /** Maximum time in milliseconds to wait for data read from socket. */
        const val READ_TIMEOUT_MS = 10_000L

        /** Maximum time in milliseconds to wait for data write to socket. */
        const val WRITE_TIMEOUT_MS = 10_000L
    }

    /**
     * Automatic retry policy configuration for transient network failures.
     */
    object RetryPolicy {
        /** Maximum number of retry attempts for failed network calls. */
        const val MAX_RETRY_ATTEMPTS = 3

        /** Initial delay in milliseconds before executing first retry attempt. */
        const val INITIAL_RETRY_DELAY_MS = 1_000L

        /** Backoff multiplier applied to delay between subsequent retries. */
        const val BACKOFF_MULTIPLIER = 2.0
    }

    /**
     * Google Places API response field string tokens.
     */
    object Fields {
        const val ID = "places.id"
        const val DISPLAY_NAME = "places.displayName"
        const val FORMATTED_ADDRESS = "places.formattedAddress"
        const val LOCATION = "places.location"
        const val NATIONAL_PHONE_NUMBER = "places.nationalPhoneNumber"
        const val INTERNATIONAL_PHONE_NUMBER = "places.internationalPhoneNumber"
        const val WEBSITE_URI = "places.websiteUri"
        const val RATING = "places.rating"
        const val USER_RATING_COUNT = "places.userRatingCount"
        const val REGULAR_OPENING_HOURS = "places.regularOpeningHours"
        const val BUSINESS_STATUS = "places.businessStatus"
        const val PRICE_LEVEL = "places.priceLevel"
        const val PRIMARY_TYPE = "places.primaryType"
        const val PRIMARY_TYPE_DISPLAY_NAME = "places.primaryTypeDisplayName"
        const val TYPES = "places.types"
        const val ADDRESS_COMPONENTS = "places.addressComponents"
        const val PLUS_CODE = "places.plusCode"
        const val VIEWPORT = "places.viewport"
        const val GOOGLE_MAPS_URI = "places.googleMapsUri"
        const val REVIEWS = "places.reviews"
        const val PHOTOS = "places.photos"
        const val SHORT_FORMATTED_ADDRESS = "places.shortFormattedAddress"
        const val UTC_OFFSET_MINUTES = "places.utcOffsetMinutes"

        /**
         * Single Place Details field tokens (without "places." prefix).
         */
        object Details {
            const val ID = "id"
            const val DISPLAY_NAME = "displayName"
            const val FORMATTED_ADDRESS = "formattedAddress"
            const val LOCATION = "location"
            const val NATIONAL_PHONE_NUMBER = "nationalPhoneNumber"
            const val INTERNATIONAL_PHONE_NUMBER = "internationalPhoneNumber"
            const val WEBSITE_URI = "websiteUri"
            const val RATING = "rating"
            const val USER_RATING_COUNT = "userRatingCount"
            const val REGULAR_OPENING_HOURS = "regularOpeningHours"
            const val BUSINESS_STATUS = "businessStatus"
            const val PRICE_LEVEL = "priceLevel"
            const val PRIMARY_TYPE = "primaryType"
            const val TYPES = "types"
        }
    }

    /**
     * Optimized Google Places FieldMask configurations built from immutable lists to minimize API costs.
     */
    object FieldMasks {
        /**
         * Immutable list of fields requested for Text Search queries.
         */
        val TEXT_SEARCH_FIELDS: List<String> = listOf(
            Fields.ID,
            Fields.DISPLAY_NAME,
            Fields.FORMATTED_ADDRESS,
            Fields.LOCATION,
            Fields.NATIONAL_PHONE_NUMBER,
            Fields.INTERNATIONAL_PHONE_NUMBER,
            Fields.WEBSITE_URI,
            Fields.RATING,
            Fields.USER_RATING_COUNT,
            Fields.REGULAR_OPENING_HOURS,
            Fields.BUSINESS_STATUS,
            Fields.PRICE_LEVEL,
            Fields.PRIMARY_TYPE,
            Fields.PRIMARY_TYPE_DISPLAY_NAME,
            Fields.TYPES,
            Fields.ADDRESS_COMPONENTS,
            Fields.PLUS_CODE,
            Fields.VIEWPORT,
            Fields.GOOGLE_MAPS_URI,
            Fields.REVIEWS,
            Fields.PHOTOS,
            Fields.SHORT_FORMATTED_ADDRESS,
            Fields.UTC_OFFSET_MINUTES
        )

        /**
         * Immutable list of fields requested for Place Details queries.
         */
        val PLACE_DETAILS_FIELDS: List<String> = listOf(
            Fields.Details.ID,
            Fields.Details.DISPLAY_NAME,
            Fields.Details.FORMATTED_ADDRESS,
            Fields.Details.LOCATION,
            Fields.Details.NATIONAL_PHONE_NUMBER,
            Fields.Details.INTERNATIONAL_PHONE_NUMBER,
            Fields.Details.WEBSITE_URI,
            Fields.Details.RATING,
            Fields.Details.USER_RATING_COUNT,
            Fields.Details.REGULAR_OPENING_HOURS,
            Fields.Details.BUSINESS_STATUS,
            Fields.Details.PRICE_LEVEL,
            Fields.Details.PRIMARY_TYPE,
            Fields.Details.TYPES,
            "addressComponents",
            "plusCode",
            "viewport",
            "googleMapsUri",
            "reviews",
            "photos",
            "shortFormattedAddress",
            "utcOffsetMinutes"
        )

        /**
         * Comma-separated FieldMask string for Text Search queries.
         */
        val TEXT_SEARCH_DEFAULT: String = TEXT_SEARCH_FIELDS.joinToString(",")

        /**
         * Comma-separated FieldMask string for Place Details queries.
         */
        val PLACE_DETAILS_DEFAULT: String = PLACE_DETAILS_FIELDS.joinToString(",")
    }

    /**
     * Default fallbacks and query parameter boundaries.
     * Note: Region code has no hardcoded default to avoid region bias; region should be provided
     * dynamically via DiscoveryRequest or ConnectorConfig.
     */
    object Defaults {
        /** Default BCP-47 language tag for search response localization. */
        const val DEFAULT_LANGUAGE_CODE = "en"

        /** Default search radius in meters when performing radial location searches. */
        const val DEFAULT_SEARCH_RADIUS_METERS = 5_000

        /** Default page size for Text Search results. */
        const val DEFAULT_PAGE_SIZE = 20

        /** Maximum page size permitted by Google Places Text Search (New). */
        const val DEFAULT_MAX_PAGE_SIZE = 20
    }

    /**
     * Pagination JSON key names used by Google Places API (New).
     */
    object Pagination {
        /** Key name for pagination token returned in search response payload. */
        const val NEXT_PAGE_TOKEN_KEY = "nextPageToken"

        /** Key name for page token submitted in search request payload. */
        const val PAGE_TOKEN_KEY = "pageToken"
    }
}
