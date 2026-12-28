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
        versionCode = 3
        versionName = "2.1.0"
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
