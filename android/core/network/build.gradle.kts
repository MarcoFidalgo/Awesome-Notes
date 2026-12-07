plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.marcofidalgo.core.network"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 33

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

}

dependencies {
    testImplementation(libs.junit)

    implementation(libs.bundles.retrofit)
    implementation(libs.moshi)

    // Hilt
    implementation(libs.bundles.hilt)
    ksp(libs.hilt.compiler)
}