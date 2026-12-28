plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "io.github.ngohtrongtin.colorpatch"
    compileSdk = 34

    defaultConfig {
        applicationId = "io.github.ngohtrongtin.colorpatch"
        minSdk = 33
        targetSdk = 33
        versionCode = 20
        versionName = "14.3"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    compileOnly("de.robv.android.xposed:api:82")
}

// Copy release APK to dist/CC_ColorPatch.apk
tasks.register("copyReleaseApk") {
    dependsOn("assembleRelease")
    doNotTrackState("Writes into a shared dist folder outside the module build dir")
    doLast {
        val apk = layout.buildDirectory.dir("outputs/apk/release").get().asFile
            .listFiles()
            ?.singleOrNull { it.extension == "apk" }
            ?: error("Release APK not found")
        val dist = rootProject.layout.projectDirectory.dir("dist").asFile
        dist.mkdirs()
        val out = dist.resolve("CC_ColorPatch.apk")
        apk.copyTo(out, overwrite = true)
        logger.lifecycle("Copied ${apk.name} -> ${out.absolutePath}")
    }
}
