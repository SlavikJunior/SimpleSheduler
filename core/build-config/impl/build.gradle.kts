import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
}

val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        load(localPropertiesFile.inputStream())
    }
}

val callTimeOut: String = localProperties.getProperty("CALL_TIMEOUT_SEC", "\"\"")
val readTimeOut: String = localProperties.getProperty("READ_TIMEOUT_SEC", "\"\"")
val writeTimeOut: String = localProperties.getProperty("WRITE_TIMEOUT_SEC", "\"\"")
val cacheSize: String = localProperties.getProperty("CACHE_SIZE", "\"\"")
val yandexApiKey: String = localProperties.getProperty("YANDEX_API_KEY", "\"\"")
val yandexBaseUrl: String = localProperties.getProperty("YANDEX_BASE_URL", "\"\"")

android {
    namespace = "com.github.slavikjunior.buildconfig.impl"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        minSdk = 23

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")

        buildConfigField("String", "CALL_TIMEOUT_SEC", "\"$callTimeOut\"")
        buildConfigField("String", "READ_TIMEOUT_SEC", "\"$readTimeOut\"")
        buildConfigField("String", "WRITE_TIMEOUT_SEC", "\"$writeTimeOut\"")
        buildConfigField("String", "CACHE_SIZE", "\"$cacheSize\"")
        buildConfigField("String", "YANDEX_API_KEY", "\"$yandexApiKey\"")
        buildConfigField("String", "YANDEX_BASE_URL", "\"$yandexBaseUrl\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies {
    implementation(project(path = ":core:build-config:api"))

    implementation(libs.dagger.core)
    ksp(libs.dagger.compiler)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}