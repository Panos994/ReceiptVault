import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// Release signing: read from keystore.properties (local, never committed)
// or from environment variables (CI). If neither exists, the release build
// is produced unsigned.
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

fun signingValue(propKey: String, envKey: String): String? =
    keystoreProps.getProperty(propKey) ?: System.getenv(envKey)

val releaseStoreFile = signingValue("storeFile", "RV_KEYSTORE_FILE")

android {
    namespace = "io.github.panos994.receiptvault"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "io.github.panos994.receiptvault"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (releaseStoreFile != null) {
            create("release") {
                storeFile = file(releaseStoreFile)
                storePassword = signingValue("storePassword", "RV_KEYSTORE_PASSWORD")
                keyAlias = signingValue("keyAlias", "RV_KEY_ALIAS")
                keyPassword = signingValue("keyPassword", "RV_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            // Lets the debug build live next to the installed release on the same phone
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
            if (releaseStoreFile != null) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)
    implementation(libs.glide)
    implementation(libs.work.runtime)
}
