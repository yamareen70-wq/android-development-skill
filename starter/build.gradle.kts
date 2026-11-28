plugins {
    alias(libs.plugins.android.application) apply false
    // Align the KGP on the root classpath; AGP's built-in Kotlin is used in app.
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
