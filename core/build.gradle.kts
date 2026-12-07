import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Platform-neutral course logic shared by the native apps and Lite (web).
// Keep it free of Compose UI, Room, DataStore and Calf; see docs/adr/0001-web-dom-compose-html-over-core.md.
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.metro)
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.testBalloon)
}

kotlin {
    explicitApi()

    iosArm64()
    iosSimulatorArm64()
    js(IR) {
        browser()
    }

    androidLibrary {
        namespace = "org.mpc.core"
        compileSdk =
            libs.versions.android.compileSdk
                .get()
                .toInt()
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        withHostTest {}
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.ktor.client.core) // HttpClient is in the data source and installCourseJson signatures
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            api(libs.kotlinx.coroutines.core)
            api(libs.kotlinx.serialization.json)
            api(libs.kotlinx.datetime)
            api(libs.androidx.lifecycle.viewmodel)
            api(libs.metrox.viewmodel)
            implementation(libs.kermit)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.testBalloon.frameworkCore)
            implementation(libs.ktor.client.mock)
        }
    }
}

detekt {
    toolVersion = "2.0.0-alpha.5"
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
}

ktlint {
    version.set(libs.versions.ktlint)
    filter {
        exclude {
            "/build/generated/" in it.file.invariantSeparatorsPath
        }
    }
}
