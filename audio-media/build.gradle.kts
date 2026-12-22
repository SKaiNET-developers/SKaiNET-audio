plugins {
    alias(libs.plugins.skainet.multiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.vanniktech.mavenPublish)
}

// Audio as a SKaiNET tensor with its sample rate and channel layout. The only module that
// depends on the SKaiNET engine; the other modules stay free of it.
// Targets: gradle.properties (skainet.targets). kotlin-test in commonTest is automatic.
skainet {
    namespace = "sk.ainet.audio.media"
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.skainet.lang.core)
        }
    }
}
