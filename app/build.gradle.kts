import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Properties
import org.gradle.api.provider.ValueSource
import org.gradle.api.provider.ValueSourceParameters

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

abstract class BuildInstant : ValueSource<Long, ValueSourceParameters.None> {
    override fun obtain(): Long = Instant.now().epochSecond
}

val buildEpochSeconds = providers.gradleProperty("buildEpochSeconds")
    .map(String::toLong)
    .orElse(providers.of(BuildInstant::class) {})
    .get()

val computedVersionCode = (buildEpochSeconds - 1_500_000_000L).toInt()
val computedVersionName = DateTimeFormatter.ofPattern("yyyy.MM.dd.HHmm")
    .withZone(ZoneOffset.UTC)
    .format(Instant.ofEpochSecond(buildEpochSeconds))

val keystoreProps = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.isFile) file.inputStream().use(::load)
}

fun signingValue(prop: String, env: String): String? =
    keystoreProps.getProperty(prop)?.takeIf(String::isNotBlank)
        ?: providers.environmentVariable(env).orNull?.takeIf(String::isNotBlank)

val keystorePath = signingValue("storeFile", "KEYSTORE_FILE")
val keystorePassword = signingValue("storePassword", "KEYSTORE_PASSWORD")
val signingKeyAlias = signingValue("keyAlias", "KEY_ALIAS")
val signingKeyPassword = signingValue("keyPassword", "KEY_PASSWORD")
val hasReleaseSigning = keystorePath != null &&
    keystorePassword != null &&
    signingKeyAlias != null &&
    signingKeyPassword != null

android {
    namespace = "io.github.sobakintech.nodoze"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "io.github.sobakintech.nodoze"
        minSdk = 33
        targetSdk = 37
        versionCode = providers.gradleProperty("versionCode").map(String::toInt).getOrElse(computedVersionCode)
        versionName = providers.gradleProperty("versionName").getOrElse(computedVersionName)
    }

    signingConfigs {
        if (
            keystorePath != null &&
            keystorePassword != null &&
            signingKeyAlias != null &&
            signingKeyPassword != null
        ) {
            create("release") {
                storeFile = rootProject.file(keystorePath)
                storePassword = keystorePassword
                keyAlias = signingKeyAlias
                keyPassword = signingKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.13.1")
}
