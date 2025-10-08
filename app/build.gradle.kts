plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    kotlin("kapt")
}

android {
    namespace = "com.example.paymentsapp"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.paymentsapp"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "0.1"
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
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.4"
    }
}

dependencies {
    val composeUi = "androidx.compose.ui:ui:1.5.1"
    val composeMaterial = "androidx.compose.material:material:1.5.1"
    val composeUiTooling = "androidx.compose.ui:ui-tooling-preview:1.5.1"
    implementation(composeUi)
    implementation(composeMaterial)
    implementation(composeUiTooling)
    implementation("androidx.activity:activity-compose:1.8.0")

    // Room
    implementation("androidx.room:room-runtime:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")

    // WorkManager
    implementation("androidx.work:work-runtime-ktx:2.8.1")

    // Lifecycle / ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")

    // Kotlin Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // Material icons
    implementation("androidx.compose.material:material-icons-core:1.5.1")
    implementation("androidx.compose.material:material-icons-extended:1.5.1")

    debugImplementation("androidx.compose.ui:ui-tooling:1.5.1")
}

// If you want DB encryption with SQLCipher, add dependency:
// implementation("net.zetetic:android-database-sqlcipher:4.6.0")
// and use SupportFactory with Room.databaseBuilder(...).openHelperFactory(supportFactory)
