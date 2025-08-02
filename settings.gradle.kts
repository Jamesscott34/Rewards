/**
 * Gradle Settings Configuration for Children's Rewards App
 * 
 * This file configures the Gradle build system settings including:
 * - Plugin management and repositories
 * - Dependency resolution management
 * - Project structure and module inclusion
 * 
 * The project uses Google's Maven repository for Android-specific dependencies
 * and Maven Central for general Java/Kotlin libraries.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

// Plugin management configuration - defines where to find build plugins
pluginManagement {
    repositories {
        // Google's Maven repository for Android-specific plugins
        google {
            content {
                // Include only Android and Google-related groups for security
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        // Maven Central for general plugins
        mavenCentral()
        // Gradle Plugin Portal for additional plugins
        gradlePluginPortal()
    }
}

// Dependency resolution management - controls how dependencies are resolved
dependencyResolutionManagement {
    // Fail if project repositories are defined (enforces centralized dependency management)
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // Google's Maven repository for Android dependencies
        google()
        // Maven Central for general Java/Kotlin dependencies
        mavenCentral()
    }
}

// Project name and module configuration
rootProject.name = "rewards"
// Include the main app module
include(":app")
 