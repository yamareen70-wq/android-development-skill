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

// Mandatory checks; successful checks are incremental, all relevant source and resource inputs are tracked.
val resourceCheckPython = providers.environmentVariable("PYTHON").orElse(if (System.getProperty("os.name").startsWith("Windows", ignoreCase = true)) "python" else "python3")
val resourceCheckSources = rootProject.fileTree(rootProject.projectDir) {
    include("**/*.kt", "**/*.java", "**/*.xml", "**/*.kts", "**/*.gradle", "**/*.toml")
    exclude("**/build/**", "**/.gradle/**", "**/.git/**", "**/.idea/**")
}
fun registerResourceCheck(taskName: String, scriptName: String) = tasks.register<Exec>(taskName) {
    val script = rootProject.file("tools/$scriptName")
    val stamp = layout.buildDirectory.file("verification/$taskName.ok")
    inputs.file(script)
    inputs.files(resourceCheckSources).withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.property("pythonInterpreter", resourceCheckPython)
    outputs.file(stamp)
    commandLine(resourceCheckPython.get(), script.absolutePath, rootProject.projectDir.absolutePath)
    doLast {
        stamp.get().asFile.apply { parentFile.mkdirs(); writeText("passed") }
    }
}
val checkUiResources = registerResourceCheck("checkUiResources", "check-ui-resources.py")
val checkTranslations = registerResourceCheck("checkTranslations", "check-translations.py")
val checkMaterial3 = registerResourceCheck("checkMaterial3", "check-material3.py")
tasks.matching { it.name == "preBuild" }.configureEach { dependsOn(checkUiResources, checkTranslations, checkMaterial3) }
