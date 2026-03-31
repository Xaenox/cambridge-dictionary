import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        load(localPropertiesFile.inputStream())
    }
}

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.kotlinxSerialization)
    kotlin("native.cocoapods")
}

kotlin {
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    iosX64()
    iosArm64()
    iosSimulatorArm64()

    cocoapods {
        summary = "Cambridge Dictionary shared module"
        homepage = "https://github.com/xaenox/cambridge-dictionary"
        version = "1.4.1"
        ios.deploymentTarget = "16.0"
        podfile = project.file("../iosApp/Podfile")
        framework {
            baseName = "ComposeApp"
            isStatic = true
        }

        pod("FirebaseAuth") {
            version = "~> 11.2"
            extraOpts += listOf("-compiler-option", "-fmodules")
        }
        pod("FirebaseFirestore") {
            version = "~> 11.2"
            moduleName = "FirebaseFirestoreInternal"
            packageName = "cocoapods.FirebaseFirestore"
            extraOpts += listOf("-compiler-option", "-fmodules")
        }
        pod("FirebaseAnalytics") {
            version = "~> 11.2"
            extraOpts += listOf("-compiler-option", "-fmodules")
        }
        pod("FirebaseCrashlytics") {
            version = "~> 11.2"
            extraOpts += listOf("-compiler-option", "-fmodules")
        }
        pod("FirebaseMessaging") {
            version = "~> 11.2"
            extraOpts += listOf("-compiler-option", "-fmodules")
        }
        pod("FirebaseRemoteConfig") {
            version = "~> 11.2"
            extraOpts += listOf("-compiler-option", "-fmodules")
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
            implementation(libs.androidx.compose.font)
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
        versionCode = 13
        versionName = "1.4.1"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            buildConfigField("String", "REVENUECAT_API_KEY", "\"${localProperties.getProperty("REVENUECAT_API_KEY", "")}\"")
            buildConfigField("String", "GOOGLE_AUTH_SERVER_ID", "\"${localProperties.getProperty("GOOGLE_AUTH_SERVER_ID", "")}\"")
            buildConfigField("String", "AMPLITUDE_API_KEY", "\"${localProperties.getProperty("AMPLITUDE_API_KEY", "")}\"")
            buildConfigField("String", "APPSFLYER_API_KEY", "\"${localProperties.getProperty("APPSFLYER_API_KEY", "")}\"")
        }
        getByName("debug") {
            buildConfigField("String", "REVENUECAT_API_KEY", "\"${localProperties.getProperty("REVENUECAT_API_KEY", "")}\"")
            buildConfigField("String", "GOOGLE_AUTH_SERVER_ID", "\"${localProperties.getProperty("GOOGLE_AUTH_SERVER_ID", "")}\"")
            buildConfigField("String", "AMPLITUDE_API_KEY", "\"${localProperties.getProperty("AMPLITUDE_API_KEY", "")}\"")
            buildConfigField("String", "APPSFLYER_API_KEY", "\"${localProperties.getProperty("APPSFLYER_API_KEY", "")}\"")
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
    dependencies {
        debugImplementation(compose.uiTooling)
    }
}
