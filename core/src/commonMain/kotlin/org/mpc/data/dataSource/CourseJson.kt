package org.mpc.data.dataSource

import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy

@OptIn(ExperimentalSerializationApi::class)
private val courseJson = Json {
    namingStrategy = JsonNamingStrategy.SnakeCase
    ignoreUnknownKeys = true
    explicitNulls = false
}

/**
 * Decodes the course data JSON that [StaticRemoteCourseDataSource] reads. raw.githubusercontent.com serves it
 * as text/plain, so JSON is registered for that content type too.
 */
public fun HttpClientConfig<*>.installCourseJson() {
    install(ContentNegotiation) {
        json(courseJson, contentType = ContentType.Text.Plain)
        json(courseJson, contentType = ContentType.Application.Json)
    }
}
