/**
 * Top-level build file for the Children's Rewards App
 * 
 * This file configures the build system for the entire project. It defines:
 * - Common plugins used across all modules
 * - Project-wide build configurations
 * - Shared dependencies and versions
 * 
 * The app is built using Gradle with Kotlin DSL and targets Android API level 34.
 * All dependencies are managed through the version catalog in gradle/libs.versions.toml.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // Android Application plugin - provides Android-specific build tasks
    alias(libs.plugins.android.application) apply false
    
    // Kotlin Android plugin - enables Kotlin support for Android
    alias(libs.plugins.kotlin.android) apply false
    
    // Kotlin Compose plugin - enables Jetpack Compose UI framework
    alias(libs.plugins.kotlin.compose) apply false
}