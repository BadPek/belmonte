plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.belmonte"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.belmonte"
        minSdk = 36
        // 36 y no 37: Android 17 bloquea la red local (10.0.2.2 = el PC) a las apps que apuntan a SDK 37
        // si no piden el permiso ACCESS_LOCAL_NETWORK. Con 36 la app puede llamar al backend local.
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // Sin optimización R8: con "packageScope" parcial, R8 rompía clases de Kotlin
            // (IllegalAccessError al abrir el APK release). El APK queda un poco más grande, pero estable.
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation("androidx.compose.material:material-icons-extended")
    implementation(libs.google.code.scanner)

    // Retrofit: cliente HTTP para consumir la API REST del backend (Gson convierte JSON <-> data class)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    // MapLibre: mapa dentro de la app (mismo que AppOpenMap del profe)
    implementation(libs.maplibre.compose)
    runtimeOnly(libs.maplibre.runtime)
}