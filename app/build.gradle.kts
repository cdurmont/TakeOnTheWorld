import com.google.firebase.appdistribution.gradle.firebaseAppDistribution

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.firebase.appdistribution)
}

val signingProperties = listOf("storeFile", "storePassword", "keyAlias", "keyPassword")

fun releaseSigning(): Map<String, String>? =
    signingProperties
        .associateWith { propName -> providers.gradleProperty("totw.$propName").orNull ?: return null }

android {
    namespace = "net.durmont.takeontheworld"
    compileSdk {
        version =
            release(37) {
                minorApiLevel = 2
            }
    }

    defaultConfig {
        applicationId = "net.durmont.takeontheworld"
        minSdk = 31
        targetSdk = 37
        versionCode = 1
        versionName = "0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        val signing = releaseSigning()
        if (signing != null) {
            create("release") {
                storeFile = file(signing.getValue("storeFile"))
                storePassword = signing.getValue("storePassword")
                keyAlias = signing.getValue("keyAlias")
                keyPassword = signing.getValue("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")

            firebaseAppDistribution {
                appId = "1:52657047607:android:72974c812a29eeddd657b2"
                artifactType = "APK"
                groups = "famille"
                releaseNotesFile = "app/release-notes.txt"
            }

            // R8 on the whole app. Do not limit it with packageScope (experimental): with AGP 9.5.3, it
            // broke the Kotlin library, and the app crashed at startup with an IllegalAccessError.
            optimization {
                enable = true
            }
        }
    }
    compileOptions {
        // With AGP's built-in Kotlin, the Kotlin jvmTarget follows targetCompatibility.
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
}

// Without its key, a release APK would be built unsigned, and nobody could install it.
// Only packaging is blocked: debug builds, tests and lint still work without the key.
val checkReleaseSigning by tasks.registering {
    val missing = signingProperties.map { "totw.$it" }.filterNot { providers.gradleProperty(it).isPresent }
    doLast {
        check(missing.isEmpty()) { "Release signing: missing $missing in ~/.gradle/gradle.properties" }
    }
}
tasks.named { it == "packageRelease" }.configureEach { dependsOn(checkReleaseSigning) }

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.kotlinx.serialization.core)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
