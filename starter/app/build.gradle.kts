plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}
android {
    namespace = "skill.template"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }
    defaultConfig {
        applicationId = "skill.template"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0.0"
    }
    androidResources { localeFilters += listOf("en", "ar") }
    buildFeatures { compose = true }
    testOptions {
        unitTests.all { it.systemProperty("palette.resource.file", file("src/main/res/values/colors.xml").absolutePath) }
    }
    lint {
        abortOnError = true
        fatal += setOf("HardcodedText", "SetTextI18n", "MissingTranslation", "ExtraTranslation", "StringFormatMatches", "StringFormatInvalid")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(libs.versions.java.get())
        targetCompatibility = JavaVersion.toVersion(libs.versions.java.get())
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}
dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.navigation.compose)
    implementation(libs.datastore.preferences)
    implementation(libs.core.splashscreen)
    testImplementation(libs.junit)
}

// Python 3 is required; fail closed before any app build.
val checkUiResources by tasks.registering(Exec::class) {
    val python = providers.environmentVariable("PYTHON").orElse(if (System.getProperty("os.name").startsWith("Windows", ignoreCase = true)) "python" else "python3")
    commandLine(python.get(), rootProject.file("tools/check-ui-resources.py").absolutePath, rootProject.projectDir.absolutePath)
}
tasks.matching { it.name == "preBuild" }.configureEach { dependsOn(checkUiResources) }

val checkTranslations by tasks.registering(Exec::class) {
    val python = providers.environmentVariable("PYTHON").orElse(if (System.getProperty("os.name").startsWith("Windows", ignoreCase = true)) "python" else "python3")
    commandLine(python.get(), rootProject.file("tools/check-translations.py").absolutePath, rootProject.projectDir.absolutePath)
}
tasks.matching { it.name == "preBuild" }.configureEach { dependsOn(checkTranslations) }
