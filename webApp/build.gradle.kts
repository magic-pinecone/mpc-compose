// Lite on the web: Compose HTML over :core, with M3E web components (docs/adr/0001-web-dom-compose-html-over-core.md).
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.ktlint)
}

kotlin {
    js(IR) {
        browser {
            commonWebpackConfig {
                outputFileName = "webApp.js"
                // The dev machine may have no display; never try to open a browser.
                devServer = devServer?.copy(open = false, port = 8080)
            }
        }
        binaries.executable()
    }

    sourceSets {
        jsMain.dependencies {
            implementation(projects.core)
            implementation(libs.compose.html.core)
            implementation(libs.compose.runtime)
            implementation(libs.ktor.client.js)
            // Pinned: M3E is pre-1.0 and the Mpc* wrappers depend on its element APIs.
            implementation(npm("@m3e/web", "2.14.1"))
            implementation(npm("lit", "3.3.1"))
        }
    }
}
