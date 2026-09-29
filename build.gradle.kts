// Top-level build file: configuration common to all sub-projects/modules.
plugins {
    // Android Application plugin defined in libs.versions.toml
    alias(libs.plugins.android.application) apply false 
    // Google Services plugin for Firebase, applied at module level later
    alias(libs.plugins.google.services) apply false
}