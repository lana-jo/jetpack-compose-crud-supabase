import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.android)
    kotlin("plugin.serialization") version "2.3.0"
    alias(libs.plugins.devtoolsKsp)
}
/*

val properties = Properties().apply {
    rootProject.file("local.properties").reader().use(::load)
}

val baseUrl = properties.getProperty("BASE_URL") as String
val  apiKey= properties.getProperty("API_KEY") as String
*/


val properties = Properties().apply {
    rootProject.file("local.properties").reader().use(::load)
}

val baseUrl = properties["BASE_URL"] as String
val apiKey = properties["API_KEY"] as String


android {
    namespace = "com.lanajauhar.coba"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.lanajauhar.coba"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"


        buildConfigField("String", "BASE_URL", "\"$baseUrl\"")
        buildConfigField("String", "API_KEY", "\"$apiKey\"")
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {

    // Compose
    implementation(libs.androidx.material)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Supabase (Kotlin)
    implementation(platform(libs.supabase.bom))
    implementation(libs.postgrest.kt)
    implementation(libs.auth.kt)
    implementation(libs.realtime.kt)

    // Ktor (network)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.utils)

//    icon
    implementation(libs.androidx.material.icons.extended)

    //swiperefresh
    implementation(libs.accompanist.swiperefresh)

    //serialization
    implementation(libs.kotlinx.serialization.json)

    //ksp
//    implementation(libs.kotlin.ksp)
//    ksp(libs.hilt.android.compiler)
    implementation(libs.hilt.android)
    implementation(libs.androidx.material3)

    ksp(libs.hilt.android.compiler)




    //hilt


    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)
    implementation(libs.androidx.compose.foundation)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}