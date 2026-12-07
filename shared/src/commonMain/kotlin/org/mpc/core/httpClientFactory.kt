package org.mpc.core

import io.ktor.client.HttpClient
import io.ktor.client.plugins.cache.HttpCache
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import org.mpc.data.dataSource.installCourseJson

fun createHttpClient(): HttpClient = // TODO: maybe assign platform specific engine via expect/actual could be an option
    HttpClient {
        install(Logging) {
            logger =
                object : Logger {
                    override fun log(message: String) {
                        co.touchlab.kermit.Logger
                            .d(tag = "HTTP_CLIENT") { message }
                    }
                }
            level = LogLevel.HEADERS
        }
        install(HttpCache) {
        }
        installCourseJson()
    }
