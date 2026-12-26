package ru.pavlig43.peshehod.buildlogic

import dev.detekt.gradle.Detekt
import dev.detekt.gradle.DetektCreateBaselineTask
import dev.detekt.gradle.DetektGenerateConfigTask
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.DependencyHandlerScope
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.plugin.KotlinBasePlugin

class QualityPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.plugins.withType(KotlinBasePlugin::class.java) {
            configureQuality(target)
        }
        target.pluginManager.withPlugin("com.android.application") {
            configureQuality(target)
        }
    }

    private fun configureQuality(target: Project) {
        if (target.pluginManager.hasPlugin("dev.detekt")) return
        with(target) {
            apply(plugin = libs.plugins.detekt.get().pluginId)

            val kotlinSources = fileTree(projectDir) {
                include("src/**/*.kt")
                include("*.gradle.kts")
                exclude("src/test*/**", "src/*Test*/**")
                exclude("**/build/**", "**/generated/**", "**/ksp/**")
            }

            val defaultConfig = rootProject.file("default-detekt-config.yml")
            extensions.configure<DetektExtension> {
                config.setFrom(defaultConfig)
                buildUponDefaultConfig.set(true)
                autoCorrect.set(false)
                parallel.set(true)
                ignoreFailures.set(true)
            }

            tasks.register<Detekt>("detektAutoFix") {
                group = "formatting"
                description = "Runs Detekt auto-correction for this project."
                setSource(kotlinSources)
                autoCorrect.set(true)
                config.setFrom(rootProject.file("gradle/detekt-no-console.yml"), defaultConfig)
                doNotTrackState("Restoring reports from cache would skip in-place source corrections.")

                reportDetektFailures()
            }

            tasks.withType<Detekt>().configureEach {
                if (name == "detekt") {
                    setSource(kotlinSources)
                }
                // The plain task already covers all non-test source sets, including iOS.
                // Keep compilation tasks for their additional type-aware analysis.
                if (name.endsWith("SourceSet")) {
                    enabled = false
                }

                exclude { element ->
                    val path = element.file.invariantSeparatorsPath
                    path.contains("/build/") ||
                        path.contains("/generated/") ||
                        path.contains("/ksp/")
                }

                val writeReports = name != "detektAutoFix"
                reports {
                    html.required.set(writeReports)
                    markdown.required.set(writeReports)
                    sarif.required.set(writeReports)
                    checkstyle.required.set(writeReports)
                    checkstyle.outputLocation.set(
                        target.layout.buildDirectory.file("reports/detekt/$name.xml"),
                    )
                }

                jvmTarget.set(libs.versions.java)
                ignoreFailures.set(true)
                if (name != "detektAutoFix") {
                    autoCorrect.set(false)
                }
            }

            tasks.withType<DetektGenerateConfigTask>().configureEach {
                enabled = false
            }
            tasks.withType<DetektCreateBaselineTask>().configureEach {
                enabled = false
            }

            dependencies {
                detektPlugins(libs.detekt.formatting)
            }
            withPlugin(libs.plugins.pavlig43.kmp.compose) {
                dependencies {
                    detektPlugins(libs.detekt.compose)
                }
            }
        }
    }
}

fun Detekt.reportDetektFailures(aggregate: Provider<DetektFailures>? = null) {
    if (aggregate != null) usesService(aggregate)
    // Detekt.check() is final. Run it once and preserve the original trace for --stacktrace.
    actions.clear()
    doLast {
        try {
            (this as Detekt).check()
        } catch (failure: GradleException) {
            val message = detektFailureMessage(failure) ?: throw failure
            if (aggregate == null) throw GradleException(message).apply { addSuppressed(failure) }
            aggregate.get().record(path, message, failure)
        }
    }
}

private fun DependencyHandlerScope.detektPlugins(
    dependency: Provider<MinimalExternalModuleDependency>,
) {
    add("detektPlugins", dependency)
}
