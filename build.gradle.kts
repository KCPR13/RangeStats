import io.gitlab.arturbosch.detekt.Detekt
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jlleitschuh.gradle.ktlint.KtlintExtension

plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinxSerialization) apply false
    alias(libs.plugins.kmpLibrary) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.android.lint) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.testBalloon) apply false
    alias(libs.plugins.roborazzi) apply false
    alias(libs.plugins.aboutlibraries) apply false
    alias(libs.plugins.googleServices) apply false
    alias(libs.plugins.firebaseCrashlytics) apply false
    alias(libs.plugins.kover)
}

dependencies {
    subprojects.forEach { kover(it) }
}

allprojects {
    apply(plugin = "org.jetbrains.kotlinx.kover")

    extensions.configure<KoverProjectExtension> {
        reports {
            filters {
                excludes {
                    classes(
                        "*.generated.resources.*",
                        "*_Impl",
                        "*_Impl$*",
                        "*ComposableSingletons*",
                        "*.AppDatabaseConstructor",
                        "*.AppDatabaseConstructor$*",
                        "pl.kacper.misterski.rangestats.core.testing.*",
                    )
                }
            }
        }
    }
}

subprojects {
    apply(plugin = "io.gitlab.arturbosch.detekt")
    apply(plugin = "org.jlleitschuh.gradle.ktlint")

    extensions.configure<DetektExtension> {
        buildUponDefaultConfig = true
        parallel = true
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    }

    extensions.configure<KtlintExtension> {
        filter {
            exclude { it.file.path.replace('\\', '/').contains("/build/") }
        }
    }

    afterEvaluate {
        val kotlinMultiplatform = extensions.findByType<KotlinMultiplatformExtension>()
        if (kotlinMultiplatform != null) {
            tasks.withType<Detekt>().configureEach {
                setSource(
                    kotlinMultiplatform.sourceSets.flatMap { it.kotlin.srcDirs }
                        .filterNot { it.path.contains("${File.separator}build${File.separator}") },
                )
            }

            // KtlintExtension's filter{} block above does not exclude generated Compose
            // resource sources from the per-source-set check/format tasks (they crash the
            // configuration cache if filtered via source.matching{}), so rebuild each task's
            // source from the same clean srcDirs Detekt uses above, instead of filtering it.
            tasks.withType<org.jlleitschuh.gradle.ktlint.tasks.BaseKtLintCheckTask>().configureEach {
                val sourceSetName = name.substringAfter("Over").substringBefore("SourceSet")
                    .replaceFirstChar { it.lowercaseChar() }
                kotlinMultiplatform.sourceSets.findByName(sourceSetName)?.let { sourceSet ->
                    setSource(
                        sourceSet.kotlin.srcDirs
                            .filterNot { it.path.contains("${File.separator}build${File.separator}") },
                    )
                }
            }
        }
    }
}
apply(from = "design/screens/screen_flow_check.gradle.kts")
