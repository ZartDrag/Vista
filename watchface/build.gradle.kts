import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// Release signing is read from a keystore properties file kept outside the repository,
// so no secrets are committed. When the file is absent, the release build stays unsigned.
val releaseKeystorePropsFile = file(
    providers.gradleProperty("vistaKeystoreProperties").getOrElse("/workspace/vista-keys/keystore.properties")
)
val releaseKeystoreProps = Properties().apply {
    if (releaseKeystorePropsFile.exists()) {
        releaseKeystorePropsFile.inputStream().use { load(it) }
    }
}
val hasReleaseKeystore = releaseKeystorePropsFile.exists()

android {
    enableKotlin = false
    namespace = "com.zartdrag.vista"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.zartdrag.vista"
        // WFF version 2 requires Wear OS 5 / API 34, which is what Galaxy Watch 7 launched with.
        minSdk = 34
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
    }

    signingConfigs {
        if (hasReleaseKeystore) {
            create("release") {
                storeFile = file(releaseKeystoreProps.getProperty("storeFile"))
                storePassword = releaseKeystoreProps.getProperty("storePassword")
                keyAlias = releaseKeystoreProps.getProperty("keyAlias")
                keyPassword = releaseKeystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = true
        }
        release {
            isMinifyEnabled = true
            // Keep every raw/drawable resource. WFF packages are resource-only.
            isShrinkResources = false
            if (hasReleaseKeystore) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
}
