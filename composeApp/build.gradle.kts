plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinxSerialization)
    alias(libs.plugins.kmpLibrary)
    alias(libs.plugins.roborazzi)
}

kotlin {
    android {
        namespace = "pl.kacper.misterski.rangestats.composeapp"
        compileSdk {
            version =
                release(
                    libs.versions.android.compileSdk
                        .get()
                        .toInt(),
                )
        }
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
        experimentalProperties["android.experimental.kmp.enableAndroidResources"] = true

        withHostTestBuilder {
        }.configure {
            isIncludeAndroidResources = true
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.bundles.koin.android)
        }
        commonMain.dependencies {
            implementation(projects.core.domain)
            implementation(projects.core.ui)
            implementation(projects.core.data)
            implementation(projects.core.navigation)
            implementation(projects.core.logging)
            implementation(projects.core.analytics)
            implementation(projects.feature.session)
            implementation(projects.feature.history)
            implementation(projects.feature.ballistics)
            implementation(projects.feature.settings)
            implementation(projects.feature.onboarding)
            implementation(libs.bundles.compose)
            implementation(libs.bundles.lifecycle)
            implementation(libs.bundles.koin.compose)
            implementation(libs.navigation.compose)
            implementation(libs.material.icons.extended)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        getByName("androidHostTest") {
            dependencies {
                implementation(libs.junit)
                implementation(libs.robolectric)
                implementation(libs.roborazzi)
                implementation(libs.roborazzi.compose)
                implementation(libs.composablePreviewScanner.android)
            }
        }
    }
}

val screensOutputDir = rootProject.layout.projectDirectory.dir("docs/screens")

roborazzi {
    outputDir.set(screensOutputDir)
}

tasks.withType<Test>().configureEach {
    systemProperty("screens.outputDir", screensOutputDir.asFile.absolutePath)
    systemProperty("repo.rootDir", rootProject.layout.projectDirectory.asFile.absolutePath)
    inputs
        .files(
            listOf("core", "feature", "composeApp").map { dir ->
                fileTree(rootProject.layout.projectDirectory.dir(dir)) {
                    include("**/src/commonMain/composeResources/values*/strings.xml")
                    exclude("**/build/**")
                }
            },
        ).withPropertyName("stringsXmlFiles")
        .withPathSensitivity(PathSensitivity.RELATIVE)
}
