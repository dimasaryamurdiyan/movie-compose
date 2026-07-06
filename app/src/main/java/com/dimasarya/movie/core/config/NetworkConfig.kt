package com.dimasarya.movie.core.config

data class NetworkConfig(
    val tmdbBaseUrl: String,
    val tmdbApiKey: String,
    val tmdbBearerToken: String
) {
    val isConfigured: Boolean
        get() = tmdbBaseUrl.isNotBlank() && (tmdbApiKey.isNotBlank() || tmdbBearerToken.isNotBlank())
}
