// The icons in the four other colours. Each colour is a small app of its own, because an icon pack
// cannot change colour by itself: Theme Park and launchers read its files without starting it.
plugins {
    id("com.android.application")
}

android {
    namespace = "io.github.nokibanl.amberconsole.icons"
    compileSdk = 37

    defaultConfig {
        applicationId = "io.github.nokibanl.amberconsole.icons"
        minSdk = 35
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    // The icons and colours of each flavour are made by tools/build_icons.mjs
    flavorDimensions += "colour"
    productFlavors {
        for (name in listOf("classic", "blue", "slate", "steel")) {
            create(name) {
                dimension = "colour"
                applicationIdSuffix = ".$name"
            }
        }
    }

    buildTypes {
        release {
            // Launchers look up the icons by name, so nothing may be renamed or removed
            isMinifyEnabled = false
            isShrinkResources = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
