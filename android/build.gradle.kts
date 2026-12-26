
// Root-level Gradle configuration for Flutter + Firebase

buildscript {
    dependencies {
        // Google Services plugin
        classpath("com.google.gms:google-services:4.4.0")
    }
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

subprojects {
    // Required by Flutter for correct module evaluation
    project.evaluationDependsOn(":app")
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}
