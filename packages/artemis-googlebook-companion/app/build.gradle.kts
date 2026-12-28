plugins {
    id("com.android.application")
}

android {
    namespace = "com.artemis.googlebook"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.artemis.googlebook"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        debug {
            applicationIdSuffix = ""
            versionNameSuffix = ""
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
