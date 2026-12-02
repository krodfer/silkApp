import java.util.Properties

plugins {
    id("com.android.application")
}

val localProperties = Properties().apply {
    val arquivo = rootProject.file("local.properties")
    if (arquivo.exists()) {
        arquivo.inputStream().use { load(it) }
    }
}
val chaveDeApi = localProperties.getProperty("API_KEY") ?: ""
val chaveDaContaDeServico = localProperties.getProperty("google.sheets.service.key") ?: ""

android {
    namespace = "com.example.ufabcirco"
    compileSdk = 34

    buildFeatures {
        buildConfig = true
    }

    applicationVariants.all {
        val variant = this
        variant.outputs.all {
            val output = this as com.android.build.gradle.internal.api.ApkVariantOutputImpl
            output.outputFileName = "Aerial_${variant.versionName}.apk"
        }
    }

    defaultConfig {
        applicationId = "com.example.ufabcirco"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "versao1.2"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "API_KEY", "\"$chaveDeApi\"")
        buildConfigField("String", "GOOGLE_SHEETS_SERVICE_KEY", "\"$chaveDaContaDeServico\"")
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    packaging {
        resources {
            excludes += "META-INF/DEPENDENCIES"
        }
    }
}

dependencies {
    // AndroidX e Material
    implementation(libs.core)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.fragment)
    implementation(libs.constraintlayout)
    implementation(libs.cardview)
    implementation(libs.viewpager2)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)
    implementation(libs.flexbox)

    // Google Sheets, mídia e imagens
    implementation(libs.google.api.client.android)
    implementation(libs.google.api.services.sheets)
    implementation(libs.google.auth.library.oauth2.http)
    implementation(libs.exoplayer)
    implementation(libs.glide)
    annotationProcessor(libs.glide.compiler)

    testImplementation(libs.junit)

    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
