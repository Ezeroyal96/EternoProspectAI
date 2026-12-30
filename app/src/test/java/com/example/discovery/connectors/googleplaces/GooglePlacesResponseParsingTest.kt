package com.example.discovery.connectors.googleplaces

import com.example.discovery.connectors.googleplaces.dto.GooglePlacesSearchResponseDTO
import com.squareup.moshi.Moshi
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

class GooglePlacesResponseParsingTest {

    @Test
    fun google_places_search_response_parses_with_live_payload_shape() {
        val json = """
            {
              "places": [
                {
                  "id": "ChIJTWZhRFW1RIYRrdGa7DPzT7w",
                  "displayName": {
                    "text": "Mozart's Coffee Roasters",
                    "languageCode": "en"
                  },
                  "formattedAddress": "3825 Lake Austin Blvd, Austin, TX 78703, USA",
                  "location": {
                    "latitude": 30.2954696,
                    "longitude": -97.7839512
                  },
                  "nationalPhoneNumber": "(512) 477-2900",
                  "websiteUri": "https://mozartscoffee.com/",
                  "rating": 4.5,
                  "userRatingCount": 124,
                  "regularOpeningHours": {
                    "openNow": true,
                    "periods": [
                      {
                        "open": { "day": 0, "hour": 7, "minute": 0 },
                        "close": { "day": 1, "hour": 0, "minute": 0 }
                      }
                    ],
                    "weekdayDescriptions": [
                      "Monday: 7:00 AM – 12:00 AM",
                      "Tuesday: 7:00 AM – 12:00 AM"
                    ]
                  },
                  "businessStatus": "OPERATIONAL",
                  "primaryType": "cafe",
                  "types": ["cafe", "restaurant"],
                  "addressComponents": [
                    {
                      "longText": "3825",
                      "shortText": "3825",
                      "types": ["street_number"],
                      "languageCode": "en"
                    }
                  ],
                  "plusCode": {
                    "globalCode": "862476W8+5C",
                    "compoundCode": "76W8+5C Austin, TX, USA"
                  },
                  "viewport": {
                    "low": { "latitude": 30.2941496, "longitude": -97.7853002 },
                    "high": { "latitude": 30.2968476, "longitude": -97.7826023 }
                  },
                  "googleMapsUri": "https://maps.google.com/?cid=13569331606629044653",
                  "shortFormattedAddress": "3825 Lake Austin Blvd, Austin, TX 78703",
                  "utcOffsetMinutes": -300
                }
              ],
              "nextPageToken": "abc123"
            }
        """.trimIndent()

        val moshi = Moshi.Builder().build()
        val adapter = moshi.adapter(GooglePlacesSearchResponseDTO::class.java)
        val parsed = adapter.fromJson(json)

        assertNotNull(parsed)
        assertTrue(parsed!!.places!!.isNotEmpty())
        assertTrue(parsed.places!![0].displayName?.text?.contains("Mozart") == true)
    }

    @Test
    fun google_places_search_response_parses_gzip_compressed_payload() {
        val json = """
            {
              "places": [
                {
                  "id": "ChIJTWZhRFW1RIYRrdGa7DPzT7w",
                  "displayName": {
                    "text": "Mozart's Coffee Roasters",
                    "languageCode": "en"
                  },
                  "formattedAddress": "3825 Lake Austin Blvd, Austin, TX 78703, USA"
                }
              ],
              "nextPageToken": "abc123"
            }
        """.trimIndent()

        val gzipBytes = ByteArrayOutputStream().use { byteOut ->
            GZIPOutputStream(byteOut).use { gzip ->
                gzip.write(json.toByteArray(Charsets.UTF_8))
            }
            byteOut.toByteArray()
        }

        val decoded = gzipBytes.inputStream().use { input ->
            GZIPInputStream(input).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }

        val moshi = Moshi.Builder().build()
        val adapter = moshi.adapter(GooglePlacesSearchResponseDTO::class.java)
        val parsed = adapter.fromJson(decoded)

        assertNotNull(parsed)
        assertTrue(parsed!!.places!!.isNotEmpty())
    }
}
