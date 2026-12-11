import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

/**
 * Configuração de anúncios e assinatura. Valores de produção ficam fora do Git:
 * em ~/.gradle/gradle.properties, local.properties ou variáveis de ambiente (veja o README).
 */
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun config(name: String): String? =
    (findProperty(name) as String?) ?: localProps.getProperty(name) ?: System.getenv(name.uppercase().replace('.', '_'))

// IDs de teste oficiais do Google (https://developers.google.com/admob/android/test-ads)
val testAppId = "ca-app-pub-3940256099942544~3347511713"
val testBannerId = "ca-app-pub-3940256099942544/9214589741"
val testInterstitialId = "ca-app-pub-3940256099942544/1033173712"
val testRewardedId = "ca-app-pub-3940256099942544/5224354917"

val prodAppId = config("admob.appId")
val prodBannerId = config("admob.bannerId")
val prodInterstitialId = config("admob.interstitialId")
val prodConfigured = !prodAppId.isNullOrBlank() && !prodBannerId.isNullOrBlank() && !prodInterstitialId.isNullOrBlank()

fun quoted(value: String?) = "\"" + (value ?: "").replace("\"", "") + "\""

android {
    namespace = "br.com.ddmsoftware.periodictableexplorer"
    compileSdk = 36

    defaultConfig {
        applicationId = "br.com.ddmsoftware.periodictableexplorer"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables { useSupportLibrary = true }
        buildConfigField("String", "PRIVACY_CONTACT", quoted(config("privacy.contact")))
        buildConfigField("String", "PRIVACY_POLICY_URL", quoted(config("privacy.policyUrl")))
    }

    signingConfigs {
        create("release") {
            val storeFilePath = config("release.storeFile")
            if (!storeFilePath.isNullOrBlank()) {
                storeFile = file(storeFilePath)
                storePassword = config("release.storePassword")
                keyAlias = config("release.keyAlias")
                keyPassword = config("release.keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            // Desenvolvimento: sempre IDs de teste do Google.
            manifestPlaceholders["admobAppId"] = testAppId
            buildConfigField("boolean", "ADS_ENABLED", "true")
            buildConfigField("boolean", "ADS_TEST_MODE", "true")
            buildConfigField("String", "AD_UNIT_BANNER", quoted(testBannerId))
            buildConfigField("String", "AD_UNIT_INTERSTITIAL", quoted(testInterstitialId))
            buildConfigField("String", "AD_UNIT_REWARDED", quoted(testRewardedId))
        }
        release {
            // Produção: IDs reais só quando configurados; sem eles o app sai sem anúncios.
            manifestPlaceholders["admobAppId"] = if (prodConfigured) prodAppId!! else testAppId
            buildConfigField("boolean", "ADS_ENABLED", prodConfigured.toString())
            buildConfigField("boolean", "ADS_TEST_MODE", "false")
            buildConfigField("String", "AD_UNIT_BANNER", quoted(prodBannerId))
            buildConfigField("String", "AD_UNIT_INTERSTITIAL", quoted(prodInterstitialId))
            buildConfigField("String", "AD_UNIT_REWARDED", quoted(config("admob.rewardedId")))
            val release = signingConfigs.getByName("release")
            if (release.storeFile != null) signingConfig = release
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    androidResources {
        generateLocaleConfig = true
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.play.services.ads)
    implementation(libs.ump)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.espresso)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.kotlinx.coroutines.test)
}
