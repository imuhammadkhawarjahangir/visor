plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

val releaseKeystoreFile = providers.environmentVariable("VISOR_KEYSTORE_FILE")

val visorVersionName = providers.gradleProperty("visor.versionName").orNull
    ?: throw GradleException("Set visor.versionName=X.Y.Z in gradle.properties")
val visorVersionCode = Regex("""(0|[1-9]\d{0,2})\.(0|[1-9]\d{0,2})\.(0|[1-9]\d{0,2})""")
    .matchEntire(visorVersionName)
    ?.destructured
    ?.let { (major, minor, patch) -> major.toInt() * 1_000_000 + minor.toInt() * 1_000 + patch.toInt() }
    ?: throw GradleException("visor.versionName must be X.Y.Z with each part from 0 to 999, not \"$visorVersionName\"")

android {
    namespace = "ashborne.visor"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "ashborne.visor"
        minSdk {
            version = release(31)
        }
        targetSdk {
            version = release(37)
        }
        versionCode = visorVersionCode
        versionName = visorVersionName
    }

    signingConfigs {
        create("release") {
            storeFile = releaseKeystoreFile.map { file(it) }.orNull
            storePassword = providers.environmentVariable("VISOR_KEYSTORE_PASSWORD").orNull
            keyAlias = providers.environmentVariable("VISOR_KEY_ALIAS").orNull
            keyPassword = providers.environmentVariable("VISOR_KEY_PASSWORD").orNull
        }
    }

    buildTypes {
        getByName("release") {
            if (releaseKeystoreFile.isPresent) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.kotlinx.serialization.core)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
}
