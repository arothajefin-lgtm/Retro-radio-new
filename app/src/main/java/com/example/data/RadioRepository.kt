package com.example.data

import com.example.model.RadioCatalog
import com.example.model.RadioStation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed class StationsFetchResult {
    data class Success(val stations: List<RadioStation>) : StationsFetchResult()
    data object NetworkError : StationsFetchResult()
}

class RadioRepository(
    private val api: RadioBrowserApi = RadioApiClient.api
) {
    private val mirrors = listOf("de1", "de2", "all")

    suspend fun fetchStations(languageCode: String): StationsFetchResult = withContext(Dispatchers.IO) {
        val baseAir = if (languageCode == "malayalam") RadioCatalog.airMalayalamStations else emptyList()

        for (mirror in mirrors) {
            try {
                val url = "https://$mirror.api.radio-browser.info/json/stations/search"
                val dtos = api.searchStations(url = url, language = languageCode)
                val remoteStations = dtos
                    .filter { it.urlResolved.isNotBlank() && it.name.isNotBlank() }
                    .map { dto ->
                        val loc = listOfNotNull(
                            dto.state?.takeIf { it.isNotBlank() }?.uppercase(),
                            dto.country?.takeIf { it.isNotBlank() }?.uppercase()
                        ).joinToString(" • ").ifBlank { "WORLD • FM" }
                        RadioStation(
                            name = dto.name.trim(),
                            urlResolved = dto.urlResolved.trim(),
                            isHls = dto.hls == 1 || dto.urlResolved.contains(".m3u8", ignoreCase = true),
                            subtitle = loc
                        )
                    }
                val combined = (baseAir + remoteStations).distinctBy { it.urlResolved }
                return@withContext StationsFetchResult.Success(combined)
            } catch (_: Exception) {
                // Try next mirror
            }
        }

        if (languageCode == "malayalam") {
            StationsFetchResult.Success(baseAir)
        } else {
            StationsFetchResult.NetworkError
        }
    }
}
