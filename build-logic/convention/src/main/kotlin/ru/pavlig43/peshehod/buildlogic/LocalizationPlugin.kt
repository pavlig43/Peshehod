package ru.pavlig43.peshehod.buildlogic

import org.gradle.api.DefaultTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.register

class LocalizationPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("base")
        val ios = tasks.register("checkIosTranslations") {
            val directory = layout.projectDirectory.dir("iosApp/iosApp")
            inputs.files(listOf("en", "ru").map { directory.file("$it.lproj/InfoPlist.strings") })
            doLast { checkInfoPlist(directory.asFile) }
        }
        val localization = tasks.register("checkLocalization") {
            group = "verification"
            description = "Checks English and Russian translations and rejects inline UI text."
            dependsOn("detektLocalization", ios)
        }
        tasks.named("check").configure { dependsOn(localization) }

        subprojects {
            fun addTranslationCheck(name: String, path: String) {
                val resources = layout.projectDirectory.dir(path)
                val translations = tasks.register<CheckTranslations>(name) {
                    directory.set(resources)
                }
                localization.configure { dependsOn(translations) }
            }
            pluginManager.withPlugin("org.jetbrains.compose") {
                addTranslationCheck("checkComposeTranslations", "src/commonMain/composeResources")
            }
            pluginManager.withPlugin("com.android.application") {
                addTranslationCheck("checkAndroidTranslations", "src/main/res")
            }
        }
    }
}

abstract class CheckTranslations : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val directory: DirectoryProperty

    @TaskAction
    fun validate() = checkXmlTranslations(directory.get().asFile)
}
