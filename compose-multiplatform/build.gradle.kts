plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.dokka)
    alias(libs.plugins.maven.publish)
}

group = gropify.project.groupName
version = gropify.project.compose.multiplatform.version

kotlin {
    android {
        namespace = gropify.project.compose.multiplatform.namespace

        compileSdk {
            version = release(gropify.project.android.compileSdk.major) {
                minorApiLevel = gropify.project.android.compileSdk.minor
            }
        }
        minSdk = gropify.project.android.compose.minSdk
    }

    jvm("desktop")

    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = gropify.project.compose.multiplatform.iosModuleName
            isStatic = true
        }
        iosTarget.compilations.getByName("main") {
            cinterops {
                //  Workaround to override uikit classes
                create("uikit")
            }
        }
    }

    jvmToolchain(17)

    sourceSets {
        all {
            languageSettings {
                optIn("androidx.compose.ui.ExperimentalComposeUiApi")
                optIn("androidx.compose.foundation.ExperimentalFoundationApi")
            }
        }

        val commonMain = getByName("commonMain") {
            dependencies {
                implementation(libs.compose.runtime)
                implementation(libs.compose.foundation)

                implementation(projects.composeExtension)
            }
        }
        getByName("androidMain") {
            dependencies {
                implementation(libs.androidx.activity)
                implementation(libs.androidx.activity.compose)

                implementation(projects.uiComponent)
                implementation(projects.uiExtension)
            }
        }
        val iosArm64Main = getByName("iosArm64Main")
        val iosSimulatorArm64Main = getByName("iosSimulatorArm64Main")
        listOf(iosArm64Main, iosSimulatorArm64Main).forEach {
            it.languageSettings {
                optIn("kotlinx.cinterop.ExperimentalForeignApi")
                optIn("kotlinx.cinterop.BetaInteropApi")
            }
        }
        create("iosMain") {
            dependsOn(commonMain)
            languageSettings {
                optIn("kotlinx.cinterop.ExperimentalForeignApi")
                optIn("kotlinx.cinterop.BetaInteropApi")
            }
            iosArm64Main.dependsOn(this)
            iosSimulatorArm64Main.dependsOn(this)
        }
    }

    compilerOptions {
        // Workaround for https://youtrack.jetbrains.com/issue/KT-61573
        freeCompilerArgs = listOf("-Xexpect-actual-classes")
    }
}