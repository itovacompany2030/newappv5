
import java.util.Properties
import java.io.FileInputStream
import com.android.build.api.dsl.ApplicationExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("dev.flutter.flutter-gradle-plugin")
    id("com.google.gms.google-services")
}

// Load keystore properties
val keystorePropertiesFile =
    rootProject.projectDir.parentFile.resolve("android/key.properties")

val keystoreProperties = Properties()

if (keystorePropertiesFile.exists()) {
    FileInputStream(keystorePropertiesFile).use {
        keystoreProperties.load(it)
    }
}

// Configure Android using the AGP public DSL
extensions.configure<ApplicationExtension> {

    namespace = "com.qdocs.smartschool2026"

    compileSdk = 36
    ndkVersion = flutter.ndkVersion

    defaultConfig {
        applicationId = "com.qdocs.smartschool2026"

        minSdk = flutter.minSdkVersion
        targetSdk = flutter.targetSdkVersion

        versionCode = flutter.versionCode
        versionName = flutter.versionName
    }

    signingConfigs {
        create("release") {
            keyAlias = keystoreProperties["keyAlias"] as String?
            keyPassword = keystoreProperties["keyPassword"] as String?

            storeFile = keystoreProperties["storeFile"]?.let {
                file(it)
            }

            storePassword = keystoreProperties["storePassword"] as String?
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17

        isCoreLibraryDesugaringEnabled = true
    }

    buildTypes {
        getByName("debug") {
            isMinifyEnabled = false
            isShrinkResources = false
        }

        getByName("release") {

            if (keystoreProperties["storeFile"] != null) {
                signingConfig = signingConfigs.getByName("release")
            } else {
                signingConfig = signingConfigs.getByName("debug")
            }

            isMinifyEnabled = true
            isShrinkResources = true

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

// Kotlin compiler configuration
kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

flutter {
    source = "../.."
}

dependencies {

    // Firebase BOM
    implementation(platform("com.google.firebase:firebase-bom:33.1.2"))

    // Firebase modules
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-messaging")
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-database")
    implementation("com.google.firebase:firebase-storage")

    // Java desugaring
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.3")
}

// Copy release APK to root build directory
gradle.projectsEvaluated {

    tasks.named("assembleRelease") {

        doLast {

            val outputDir =
                layout.buildDirectory.dir("outputs/flutter-apk").get().asFile

            if (!outputDir.exists()) {
                logger.warn("Output directory not found at ${outputDir.path}")
                return@doLast
            }

            val flutterRootBuildDir =
                rootProject.projectDir.parentFile.resolve("build")

            val targetDir =
                flutterRootBuildDir.resolve("app/outputs/flutter-apk")

            targetDir.mkdirs()

            outputDir.listFiles { file ->
                file.extension == "apk"
            }?.forEach { apkFile ->

                logger.lifecycle(
                    "Copying ${apkFile.name} to ${targetDir.path}"
                )

                apkFile.copyTo(
                    targetDir.resolve(apkFile.name),
                    overwrite = true
                )
            }
        }
    }
}
