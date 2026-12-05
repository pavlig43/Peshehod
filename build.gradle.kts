import com.github.benmanes.gradle.versions.updates.DependencyUpdatesTask
import dev.detekt.gradle.Detekt
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.Delete
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.w3c.dom.Element
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.kmp.library) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlinx.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.metro) apply false
    alias(libs.plugins.pavlig43.quality) apply false
    alias(libs.plugins.android.lint) apply false
}

tasks.named<DependencyUpdatesTask>("dependencyUpdates") {
    revision = "release"
    gradleReleaseChannel = "current"
    outputFormatter = "plain,json"
    checkConstraints = true
    rejectPreReleases = true
    outputDir = layout.buildDirectory.dir("dependencyUpdates").get().asFile.path
    reportfileName = "report"

    rejectVersionIf {
        isPreRelease(candidate.version)
    }
}

abstract class DetektAllTask : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val checkstyleReports: ConfigurableFileCollection

    @get:OutputFile
    abstract val outputFile: RegularFileProperty

    @TaskAction
    fun writeFindings() {
        val xmlFactory = DocumentBuilderFactory.newInstance().apply {
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "")
            setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "")
        }
        val availableReports = checkstyleReports.files.filter { file -> file.isFile }
        check(availableReports.isNotEmpty()) { "No Detekt reports were produced. Check task and source selection." }
        val findings = availableReports
            .flatMap { report ->
                val files = xmlFactory.newDocumentBuilder().parse(report).getElementsByTagName("file")
                buildList {
                    for (fileIndex in 0 until files.length) {
                        val file = files.item(fileIndex) as Element
                        val errors = file.getElementsByTagName("error")
                        for (errorIndex in 0 until errors.length) {
                            val error = errors.item(errorIndex) as Element
                            add(
                                "${file.getAttribute("name")}:${error.getAttribute("line")}:" +
                                    "${error.getAttribute("column")}: ${error.getAttribute("message")} " +
                                    "[${error.getAttribute("source")}]",
                            )
                        }
                    }
                }
            }
            .distinct()
            .sorted()

        val report = outputFile.get().asFile
        report.parentFile.mkdirs()
        report.writeText(
            if (findings.isEmpty()) {
                "Detekt: no findings\n"
            } else {
                findings.joinToString(separator = "\n", postfix = "\n")
            },
        )

        if (findings.isEmpty()) {
            logger.lifecycle("Detekt: no findings")
        } else {
            logger.warn("Detekt findings: ${findings.size}")
            findings.forEach(logger::warn)
        }
    }
}

val prepareDetektAllReports = tasks.register<Delete>("prepareDetektAllReports")

val detektAll = tasks.register<DetektAllTask>("detektAll") {
    group = "verification"
    description = "Runs every Detekt check registered in the project."
    dependsOn(prepareDetektAllReports)
    outputFile.set(layout.buildDirectory.file("reports/detekt/detektAll.txt"))
}

val detektAutoFix = tasks.register("detektAutoFix") {
    group = "formatting"
    description = "Runs Detekt auto-correction in every Kotlin module."
}

val qualityPluginId = libs.plugins.pavlig43.quality.get().pluginId

subprojects {
    apply(plugin = qualityPluginId)

    val detektChecks = tasks.withType<Detekt>().matching { task ->
        task.name != "detektAutoFix" && !task.name.endsWith("SourceSet")
    }
    detektAll.configure {
        dependsOn(detektChecks)
    }
    detektChecks.configureEach {
        val detektTask = this
        prepareDetektAllReports.configure {
            delete(detektTask.reports.checkstyle.outputLocation)
        }
        detektTask.mustRunAfter(prepareDetektAllReports)
        detektAll.configure {
            checkstyleReports.from(detektTask.reports.checkstyle.outputLocation)
        }
    }

    detektAutoFix.configure {
        dependsOn(
            tasks.withType<Detekt>().matching { task ->
                task.name == "detektAutoFix"
            },
        )
    }
}
