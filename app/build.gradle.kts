/**
 * App Module Build Configuration for Children's Rewards App
 * 
 * This file configures the main app module build settings including:
 * - Android application plugin and namespace
 * - SDK versions and compatibility settings
 * - Build types (debug/release) and optimization
 * - Dependencies for UI, database, security, and testing
 * 
 * The app targets Android API 35 (Android 15) with minimum SDK 27 (Android 8.1).
 * Uses Java 11 for compilation and includes Room database, Material Design,
 * and security libraries for offline functionality.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

// Android Application plugin - provides Android-specific build tasks and configurations
plugins {
    alias(libs.plugins.android.application)
}

// Android-specific build configuration
android {
    // Package namespace for the application
    namespace = "com.jdscott.rewards"
    // Android SDK version to compile against (Android 15)
    compileSdk = 35

    // Default configuration for all build variants
    defaultConfig {
        // Unique application identifier for the Play Store
        applicationId = "com.jdscott.rewards"
        // Minimum Android version supported (Android 8.1)
        minSdk = 27
        // Target Android version (Android 15)
        targetSdk = 35
        // Internal version code for Play Store updates
        versionCode = 1
        // User-visible version name
        versionName = "1.0"

        // Test runner for instrumentation tests
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Build type configurations
    buildTypes {
        // Release build configuration
        release {
            // Disable code minification for simplicity (can be enabled for production)
            isMinifyEnabled = false
            // ProGuard rules for code optimization and obfuscation
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    
    // Java compilation settings
    compileOptions {
        // Use Java 11 features for compilation
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

// Project dependencies
dependencies {
    // Core Android libraries
    implementation(libs.androidx.core.ktx)           // Kotlin extensions for Android
    implementation(libs.androidx.appcompat)          // Backward compatibility library
    implementation(libs.androidx.constraintlayout)   // Flexible layout system
    implementation(libs.androidx.recyclerview)       // Efficient list/grid display
    implementation(libs.androidx.cardview)           // Material Design card components
    implementation(libs.androidx.material)           // Material Design components
    
    // Architecture Components
    implementation(libs.androidx.lifecycle.viewmodel) // ViewModel for UI state management
    implementation(libs.androidx.lifecycle.livedata)  // LiveData for reactive programming
    
    // Room Database
    implementation(libs.androidx.room.runtime)       // Room database runtime
    implementation(libs.androidx.room.ktx)           // Kotlin extensions for Room
    annotationProcessor(libs.androidx.room.compiler) // Room annotation processor
    
    // Security and Preferences
    implementation(libs.androidx.security.crypto)    // Encrypted storage utilities
    implementation(libs.androidx.preference)         // SharedPreferences management
    
    // Testing dependencies
    testImplementation(libs.junit)                   // Unit testing framework
    androidTestImplementation(libs.androidx.junit)   // Android instrumentation testing
    androidTestImplementation(libs.androidx.espresso.core) // UI testing framework
}