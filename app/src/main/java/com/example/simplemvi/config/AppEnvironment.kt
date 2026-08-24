package com.example.simplemvi.config

import com.example.simplemvi.BuildConfig

object AppEnvironment {
    val name: String = BuildConfig.ENVIRONMENT
    val backendDomain: String = BuildConfig.BACKEND_DOMAIN
    val backendBaseUrl: String = BuildConfig.BACKEND_BASE_URL

    val isProduction: Boolean = name == "prod"
}
