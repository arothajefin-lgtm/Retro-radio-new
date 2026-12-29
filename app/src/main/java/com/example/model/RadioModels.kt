package com.example.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RadioStationDto(
    @Json(name = "name") val name: String = "",
    @Json(name = "url_resolved") val urlResolved: String = "",
    @Json(name = "hls") val hls: Int = 0,
    @Json(name = "country") val country: String? = null,
    @Json(name = "state") val state: String? = null,
    @Json(name = "stationuuid") val stationUuid: String? = null
)

@JsonClass(generateAdapter = true)
data class RadioStation(
    val name: String,
    val urlResolved: String,
    val isHls: Boolean = false,
    val subtitle: String = "KERALA • INDIA"
)

data class RadioLanguage(
    val code: String,
    val scriptLabel: String,
    val englishLabel: String,
    val shortCode: String? = null
) {
    val combinedLabel: String
        get() = if (scriptLabel == englishLabel) englishLabel else "$scriptLabel — $englishLabel"
}

object RadioCatalog {
    val languages: List<RadioLanguage> = listOf(
        RadioLanguage("malayalam", "മലയാളം", "MALAYALAM", "MAL"),
        RadioLanguage("tamil", "தமிழ்", "TAMIL", "TAM"),
        RadioLanguage("hindi", "हिन्दी", "HINDI", "HIN"),
        RadioLanguage("telugu", "తెలుగు", "TELUGU", "TEL"),
        RadioLanguage("kannada", "ಕನ್ನಡ", "KANNADA", "KAN"),
        RadioLanguage("english", "English", "ENGLISH"),
        RadioLanguage("bengali", "বাংলা", "BENGALI"),
        RadioLanguage("marathi", "मराठी", "MARATHI"),
        RadioLanguage("gujarati", "ગુજરાતી", "GUJARATI"),
        RadioLanguage("punjabi", "ਪੰਜਾਬੀ", "PUNJABI"),
        RadioLanguage("urdu", "اردو", "URDU"),
        RadioLanguage("odia", "ଓଡ଼ିଆ", "ODIA"),
        RadioLanguage("assamese", "অসমীয়া", "ASSAMESE"),
        RadioLanguage("sanskrit", "संस्कृतम्", "SANSKRIT")
    )

    val quickBands: List<RadioLanguage> = listOf(
        RadioLanguage("malayalam", "മലയാളം", "MALAYALAM", "MAL"),
        RadioLanguage("tamil", "தமிழ்", "TAMIL", "TAM"),
        RadioLanguage("hindi", "हिन्दी", "HINDI", "HIN"),
        RadioLanguage("kannada", "ಕನ್ನಡ", "KANNADA", "KAN"),
        RadioLanguage("telugu", "తెలుగు", "TELUGU", "TEL")
    )

    private val airIds = listOf(
        "തൃശ്ശൂർ" to "f70fdeca437dc326",
        "കൊച്ചി" to "70400e7510e87cdf",
        "കോഴിക്കോട്" to "8321393de70015fc",
        "റിയൽ FM കോഴിക്കോട്" to "b69c296065db7627",
        "കണ്ണൂർ" to "b82c91a395fc4a7d",
        "മഞ്ചേരി" to "58390a2ed33cea4a",
        "ദേവികുളം" to "e97acc829da9bf2a",
        "കേരളം" to "6ff13de7ea9b53d7",
        "റെയിൻബോ കൊച്ചി" to "7df6f2a8c3c4d33b",
        "വിവിധ് ഭാരതി" to "ad3a8436a329e2d6"
    )

    val airMalayalamStations: List<RadioStation> = airIds.map { (city, id) ->
        RadioStation(
            name = "ആകാശവാണി $city",
            urlResolved = "https://radio.wavespb.com/live/$id/$id.m3u8",
            isHls = true,
            subtitle = "KERALA • INDIA"
        )
    }
}
