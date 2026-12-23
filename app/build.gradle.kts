import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

fun quoted(value: String): String = "\"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\""

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}

val genericProductId = providers.gradleProperty("SALAVAT_PREMIUM_PRODUCT_ID").orElse("")
val genericPublicKey = providers.gradleProperty("SALAVAT_BILLING_PUBLIC_KEY").orElse("")
val myketProductId = providers.gradleProperty("SALAVAT_MYKET_PRODUCT_ID").orElse(genericProductId).get()
val myketPublicKey = providers.gradleProperty("SALAVAT_MYKET_PUBLIC_KEY").orElse(genericPublicKey).get()
val bazaarProductId = providers.gradleProperty("SALAVAT_BAZAAR_PRODUCT_ID").orElse(genericProductId).get()
val bazaarPublicKey = providers.gradleProperty("SALAVAT_BAZAAR_PUBLIC_KEY").orElse(genericPublicKey).get()
val tapsellAppKey = providers.gradleProperty("TAPSELL_APP_KEY").orElse("").get()
val tapsellBannerId = providers.gradleProperty("TAPSELL_BANNER_ZONE_ID").orElse("").get()
val tapsellRewardedId = providers.gradleProperty("TAPSELL_REWARDED_ZONE_ID").orElse("").get()
val arionApiKey = providers.gradleProperty("ARION_API_KEY").orElse("").get()
val arionBaseUrl = providers.gradleProperty("ARION_BASE_URL").orElse("https://arion.amiraligrr.ir/api/v1").get()

android {
    namespace = "ir.amiraligrr.salavatcounter"
    compileSdk = 36

    defaultConfig {
        applicationId = "ir.amiraligrr.salavatcounter"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "1.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
        resourceConfigurations += listOf("en", "fa")

        buildConfigField("String", "TAPSELL_APP_KEY", quoted(tapsellAppKey))
        buildConfigField("String", "TAPSELL_BANNER_ZONE_ID", quoted(tapsellBannerId))
        buildConfigField("String", "TAPSELL_REWARDED_ZONE_ID", quoted(tapsellRewardedId))
        buildConfigField("String", "ARION_API_KEY", quoted(arionApiKey))
        buildConfigField("String", "ARION_BASE_URL", quoted(arionBaseUrl))
    }

    flavorDimensions += "store"

    productFlavors {
        create("myket") {
            dimension = "store"
            buildConfigField("String", "STORE", quoted("myket"))
            buildConfigField("String", "PREMIUM_PRODUCT_ID", quoted(myketProductId))
            buildConfigField("String", "BILLING_PUBLIC_KEY", quoted(myketPublicKey))
            manifestPlaceholders["marketApplicationId"] = "ir.mservices.market"
            manifestPlaceholders["marketBindAddress"] = "ir.mservices.market.InAppBillingService.BIND"
            manifestPlaceholders["marketPermission"] = "ir.mservices.market.BILLING"
            versionNameSuffix = ""
        }
        create("bazaar") {
            dimension = "store"
            buildConfigField("String", "STORE", quoted("bazaar"))
            buildConfigField("String", "PREMIUM_PRODUCT_ID", quoted(bazaarProductId))
            buildConfigField("String", "BILLING_PUBLIC_KEY", quoted(bazaarPublicKey))
            versionNameSuffix = ""
        }
    }

    signingConfigs {
        if (keystorePropertiesFile.exists()) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
            freeCompilerArgs.add("-Xannotation-default-target=param-property")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            isReturnDefaultValues = true
        }
    }

    packaging {
        resources.excludes += setOf(
            "/META-INF/{AL2.0,LGPL2.1}",
            "/META-INF/LICENSE*",
            "/META-INF/NOTICE*",
        )
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.generateKotlin", "true")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.process)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    implementation(libs.androidx.navigation.compose)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)
    implementation(libs.tapsell.sdk)
    implementation(files("libs/arion-sdk-1.0.0.aar"))
    "myketImplementation"(libs.myket.billing.client)
    implementation(libs.kotlinx.coroutines.android)

    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.room.testing)
}
