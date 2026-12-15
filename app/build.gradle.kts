import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

// Claves privadas: se leen de local.properties, que no se sube a GitHub
val claves = Properties()
val archivoClaves = rootProject.file("local.properties")
if (archivoClaves.exists()) {
    archivoClaves.inputStream().use { claves.load(it) }
}

android {
    namespace = "com.example.tecnoescapebike"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.tecnoescapebike"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        manifestPlaceholders["MAPS_API_KEY"] =
            claves.getProperty("MAPS_API_KEY", "sin_configurar")
        manifestPlaceholders["FACEBOOK_CLIENT_TOKEN"] =
            claves.getProperty("FACEBOOK_CLIENT_TOKEN", "sin_configurar")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        dataBinding = true
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    // Firebase
    implementation(platform("com.google.firebase:firebase-bom:34.11.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-messaging")

    // Login con Google
    implementation("androidx.credentials:credentials:1.5.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.5.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    implementation("com.facebook.android:facebook-login:17.0.2")
    implementation("mysql:mysql-connector-java:5.1.49")
    implementation("com.google.android.gms:play-services-maps:19.0.0")
}