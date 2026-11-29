plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "io.github.yaniel375.hua4gmonnueva"
    compileSdk = 34

    defaultConfig {
        applicationId = "io.github.yaniel375.hua4gmonnueva"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.5.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    // Tema XML de la ventana: themes.xml usa Theme.Material3.DayNight.NoActionBar,
    // que viene de la librería Material Components (no de Compose material3).
    // Versión fijada: 1.12.0.
    implementation("com.google.android.material:material:1.12.0")
    // Única familia de iconos de la app (Material Icons de Compose).
    implementation(libs.androidx.compose.material.icons.extended)
    // Cliente HTTP para la lógica del router (Fase 1).
    implementation(libs.okhttp)
    // JavaNetCookieJar (cookie SessionID del router): vive aquí, no en okhttp.
    implementation(libs.okhttp.urlconnection)

    debugImplementation(libs.androidx.compose.ui.tooling)
}
