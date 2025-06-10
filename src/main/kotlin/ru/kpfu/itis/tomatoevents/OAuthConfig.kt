package ru.kpfu.itis.tomatoevents

import com.fasterxml.jackson.annotation.JsonProperty

data class OAuthConfig(
    val web: WebConfig
) {
    data class WebConfig(
        @field:JsonProperty("client_id")
        val clientId: String,

        @field:JsonProperty("project_id")
        val projectId: String,

        @field:JsonProperty("auth_uri")
        val authUri: String,

        @field:JsonProperty("token_uri")
        val tokenUri: String,

        @field:JsonProperty("auth_provider_x509_cert_url")
        val authProviderCertUrl: String,

        @field:JsonProperty("client_secret")
        val clientSecret: String
    )
}