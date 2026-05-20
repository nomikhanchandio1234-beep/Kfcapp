package com.nadeem.kfcapp.data.remote

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.nadeem.kfcapp.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class GeocodedAddress(
    val fullAddress: String,
    val street: String,
    val area: String,
    val city: String
)

object GeocodingService {

    suspend fun reverseGeocode(lat: Double, lng: Double): GeocodedAddress? =
        withContext(Dispatchers.IO) {
            val key = BuildConfig.MAPS_API_KEY
            if (key.isBlank()) return@withContext null

            val url = URL(
                "https://maps.googleapis.com/maps/api/geocode/json" +
                        "?latlng=$lat,$lng&key=$key&language=en"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 10_000
                requestMethod = "GET"
            }
            try {
                if (conn.responseCode != 200) return@withContext null
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val response = Gson().fromJson(body, GeocodeResponse::class.java)
                if (response.status != "OK" || response.results.isEmpty()) return@withContext null
                parse(response.results)
            } catch (e: Exception) {
                null
            } finally {
                conn.disconnect()
            }
        }

    private fun parse(results: List<GeocodeResult>): GeocodedAddress {
        val primary = results.first()
        val full = primary.formattedAddress

        // Look across all returned results for the richest field values —
        // Google sometimes splits sublocality / locality across overlapping results.
        val allComponents = results.flatMap { it.addressComponents }

        fun pick(vararg types: String): String? = allComponents
            .firstOrNull { c -> types.any { it in c.types } }
            ?.longName

        val street = listOfNotNull(
            pick("street_number"),
            pick("route")
        ).joinToString(" ").ifBlank { pick("premise", "neighborhood") ?: "" }

        val area = pick(
            "sublocality_level_1",
            "sublocality",
            "neighborhood",
            "sublocality_level_2"
        ) ?: ""

        val city = pick(
            "locality",
            "administrative_area_level_2",
            "administrative_area_level_3"
        ) ?: ""

        return GeocodedAddress(
            fullAddress = full,
            street = street,
            area = area,
            city = city
        )
    }

    private data class GeocodeResponse(
        val status: String,
        val results: List<GeocodeResult>
    )

    private data class GeocodeResult(
        @SerializedName("formatted_address") val formattedAddress: String,
        @SerializedName("address_components") val addressComponents: List<AddressComponent>
    )

    private data class AddressComponent(
        @SerializedName("long_name") val longName: String,
        @SerializedName("short_name") val shortName: String,
        val types: List<String>
    )
}
