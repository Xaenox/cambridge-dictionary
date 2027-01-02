import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework
import java.util.Properties

val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        load(localPropertiesFile.inputStream())
    }
}

// Build keys: local.properties for local builds, environment variables in CI.
fun buildKey(name: String): String =
    localProperties.getProperty(name) ?: System.getenv(name).orEmpty()

// Release signing: environment variable or Gradle property (-P or ~/.gradle/gradle.properties).
// Without ANDROID_KEYSTORE_PATH the release build stays unsigned, as before; debug builds never need it.
fun signingValue(name: String): String? =
    System.getenv(name)?.takeIf { it.isNotBlank() }
        ?: (project.findProperty(name) as String?)?.takeIf { it.isNotBlank() }

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.kotlinxSerialization)
}

kotlin {
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    val xcframeworkName = "dictionary"
    val xcf = XCFramework(xcframeworkName)

//    cocoapods {
//        pod("PurchasesHybridCommon") {
//            version = libs.versions.purchases.common.get()
//            extraOpts += listOf("-compiler-option", "-fmodules")
//        }
//    }

    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = xcframeworkName
            binaryOption("bundleId", "dev.xaenox.${xcframeworkName}")
            xcf.add(this)
            isStatic = true
        }
    }

    sourceSets {
        // Add ExperimentalForeignApi opt-in for iOS
        named { it.lowercase().startsWith("ios") }.configureEach {
            languageSettings {
                optIn("kotlinx.cinterop.ExperimentalForeignApi")
            }
        }

        androidMain.dependencies {
            implementation(compose.preview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.koin.android)
            implementation(libs.androidx.core.ktx)
            implementation(libs.firebase.auth)
            implementation(libs.firebase.common)
            implementation(libs.firebase.firestore)
            implementation(project.dependencies.platform(libs.firebase.bom))
            implementation(libs.firebase.analytics)
            implementation(libs.firebase.crashlytics)
            implementation(libs.play.services.auth)
            implementation(libs.play.services.ads)
            implementation(libs.play.services.base)
            implementation(libs.androidx.credentials)
            implementation(libs.androidx.credentials.play.services.auth)
            implementation(libs.googleid)
            implementation(libs.firebase.bom)
            implementation(libs.firebase.messaging)
            implementation(libs.firebase.config)
            implementation(libs.firebase.installations)
            implementation(libs.play.services.appset)
            implementation(libs.play.services.review)
            implementation(libs.amplitude.android)
            implementation(libs.appsflyer.android)
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.decompose.main)
            implementation(libs.decompose.extentsions.compose)
            implementation(libs.decompose.extentsions.compose.experimental)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.logging)
            implementation(libs.ktor.client.serialization)
            implementation(libs.ktor.client.negotiation)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.datetime)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.androidx.compose.font)
            implementation(libs.purchases.core)
            implementation(libs.purchases.datetime)
            implementation(libs.coil.core)
            implementation(libs.coil.compose)
            implementation(libs.coil.network)
            implementation(libs.androidx.datastore.preferences.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.compose.shimmer)
            implementation(libs.multiplatform.settings)
            implementation(libs.napier)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
        }
        androidUnitTest.dependencies {
            implementation("io.mockk:mockk:1.13.13")
            // Compose UI tests on the JVM (keyboard handling of the search field)
            implementation("org.robolectric:robolectric:4.14.1")
            implementation("androidx.compose.ui:ui-test-junit4-android:1.7.5")
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
    }
}

// Force billing-client version to fix NPE crash in ProxyBillingActivity.onCreate
// See: https://issuetracker.google.com/issues/... (billing-client:7.0.0 bug)
configurations.all {
    resolutionStrategy {
        force("com.android.billingclient:billing:7.1.1")
        force("com.android.billingclient:billing-ktx:7.1.1")
    }
}

android {
    namespace = "dev.xaenox.dictionary"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    sourceSets["main"].manifest.srcFile("src/androidMain/AndroidManifest.xml")
    sourceSets["main"].res.srcDirs("src/androidMain/res")
    sourceSets["main"].resources.srcDirs("src/commonMain/resources")

    defaultConfig {
        applicationId = "dev.xaenox.dictionary"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 14
        versionName = "1.4.2"
    }
    signingConfigs {
        signingValue("ANDROID_KEYSTORE_PATH")?.let { keystorePath ->
            create("release") {
                storeFile = file(keystorePath)
                storePassword = signingValue("ANDROID_KEYSTORE_PASSWORD")
                keyAlias = signingValue("ANDROID_KEY_ALIAS")
                keyPassword = signingValue("ANDROID_KEY_PASSWORD")
            }
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release")
            buildConfigField("String", "REVENUECAT_API_KEY", "\"${buildKey("REVENUECAT_API_KEY")}\"")
            buildConfigField("String", "GOOGLE_AUTH_SERVER_ID", "\"${buildKey("GOOGLE_AUTH_SERVER_ID")}\"")
            buildConfigField("String", "AMPLITUDE_API_KEY", "\"${buildKey("AMPLITUDE_API_KEY")}\"")
            buildConfigField("String", "APPSFLYER_API_KEY", "\"${buildKey("APPSFLYER_API_KEY")}\"")
        }
        getByName("debug") {
            buildConfigField("String", "REVENUECAT_API_KEY", "\"${buildKey("REVENUECAT_API_KEY")}\"")
            buildConfigField("String", "GOOGLE_AUTH_SERVER_ID", "\"${buildKey("GOOGLE_AUTH_SERVER_ID")}\"")
            buildConfigField("String", "AMPLITUDE_API_KEY", "\"${buildKey("AMPLITUDE_API_KEY")}\"")
            buildConfigField("String", "APPSFLYER_API_KEY", "\"${buildKey("APPSFLYER_API_KEY")}\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
        // Robolectric loads manifest receivers; the Amazon IAP receiver (RevenueCat) fails bytecode verification.
        unitTests.all { it.jvmArgs("-XX:+UnlockDiagnosticVMOptions", "-XX:-BytecodeVerificationRemote") }
    }
    dependencies {
        debugImplementation(compose.uiTooling)
        // Test host activity for createComposeRule, debug builds only
        debugImplementation("androidx.compose.ui:ui-test-manifest:1.7.5")
    }
}
