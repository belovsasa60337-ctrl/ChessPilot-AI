plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.chesspilot.ai"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.chesspilot.ai"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "0.2.0"
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.05.00"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")

    // Legal chess rules, move generation, FEN and game-state handling.
    implementation("com.github.bhlangonijr:chesslib:1.3.7")

    // Stockfish 18 bundled for Android (lite NNUE network).
    implementation("fr.axl-lvy:stockfish-multiplatform-lite:0.2.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
