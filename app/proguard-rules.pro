/**
 * ProGuard Rules Configuration for Children's Rewards App
 * 
 * This file contains ProGuard rules for code obfuscation and optimization.
 * ProGuard is a code shrinker and obfuscator that removes unused code and
 * renames classes, fields, and methods to make the APK smaller and harder to reverse engineer.
 * 
 * Current configuration is minimal since code minification is disabled in build.gradle.kts.
 * These rules can be enabled by setting isMinifyEnabled = true in the release build type.
 * 
 * @author Development Team
 * @version 1.0.0
 * @since 2024
 */

# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
# This is useful for crash reporting and debugging but increases APK size
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
# This provides additional obfuscation by hiding file names in stack traces
#-renamesourcefileattribute SourceFile

# Room Database Rules (uncomment if using Room with ProGuard)
# -keep class * extends androidx.room.RoomDatabase
# -keep @androidx.room.Entity class *
# -dontwarn androidx.room.paging.**

# AndroidX Rules (uncomment if using AndroidX with ProGuard)
# -keep class androidx.** { *; }
# -keep interface androidx.** { *; }

# Material Design Rules (uncomment if using Material Design with ProGuard)
# -keep class com.google.android.material.** { *; }
# -dontwarn com.google.android.material.**

# Security Rules (uncomment if using Security library with ProGuard)
# -keep class androidx.security.** { *; }
# -dontwarn androidx.security.**