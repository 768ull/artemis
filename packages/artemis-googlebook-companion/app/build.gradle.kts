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
        versionCode = 2
        versionName = "2.0.0"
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
