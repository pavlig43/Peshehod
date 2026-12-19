import com.github.benmanes.gradle.versions.updates.DependencyUpdatesTask
import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.FailOnSeverity
import org.w3c.dom.Element
import ru.pavlig43.peshehod.buildlogic.DetektFailures
import ru.pavlig43.peshehod.buildlogic.reportDetektFailures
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
    alias(libs.plugins.detekt)
    alias(libs.plugins.metro) apply false
    alias(libs.plugins.pavlig43.quality) apply false
    alias(libs.plugins.android.lint) apply false
    alias(libs.plugins.buildkonfig) apply false
    id("peshehod.localization")
    alias(libs.plugins.jetbrains.kotlin.jvm) apply false
}

dependencies {
    detektPlugins(projects.localizationRules)
}

val detektLocalization = tasks.register<Detekt>("detektLocalization") {
    description = "Checks UI modules for hardcoded user-facing strings."
    config.setFrom("localization-rules/detekt.yml")
    disableDefaultRuleSets.set(true)
    ignoreFailures.set(false)
    failOnSeverity.set(FailOnSeverity.Info)
    include("**/*.kt")
    exclude("test*/**", "*Test*/**")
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
    @get:Internal
    abstract val failures: Property<DetektFailures>

    @get:Internal
    abstract val sourceRoot: DirectoryProperty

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
        val failure = failures.get().combined()
        check(availableReports.isNotEmpty() || failure != null) { "No Detekt reports were produced. Check task and source selection." }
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
        report.bufferedWriter().use { writer ->
            if (failure != null) writer.appendLine("Detekt: incomplete report\n${failure.message}")
            if (findings.isEmpty() && failure == null) writer.appendLine("Detekt: no findings")
            findings.forEach { writer.appendLine(it) }
        }
        val root = sourceRoot.get().asFile
        logger.lifecycle("Detekt findings: ${findings.size}")
        findings.forEach { logger.warn("${root.resolve(it.substringBefore(':'))}:${it.substringAfter(':')}") }
        if (failure != null) throw failure
    }
}

val prepareDetektAllReports = tasks.register<Delete>("prepareDetektAllReports")
val detektFailures = gradle.sharedServices.registerIfAbsent("detektFailures", DetektFailures::class.java) {}
val runningDetektAll = gradle.startParameter.taskNames.any { it.substringAfterLast(':') == "detektAll" }

val detektAll = tasks.register<DetektAllTask>("detektAll") {
    group = "verification"
    description = "Runs Detekt checks, including Android release when its API URL and key are set."
    dependsOn(prepareDetektAllReports)
    failures.set(detektFailures)
    usesService(detektFailures)
    sourceRoot.set(layout.projectDirectory)
    doNotTrackState("Print the findings and fail on analysis errors from this invocation.")
    outputFile.set(layout.buildDirectory.file("reports/detekt/detektAll.txt"))
}

val detektAutoFix = tasks.register("detektAutoFix") {
    group = "formatting"
    description = "Runs Detekt auto-correction in every Kotlin module."
}

val qualityPluginId = libs.plugins.pavlig43.quality.get().pluginId

subprojects {
    apply(plugin = qualityPluginId)

    val sources = layout.projectDirectory.dir("src")
    listOf("org.jetbrains.compose", "com.android.application").forEach { pluginId ->
        pluginManager.withPlugin(pluginId) {
            detektLocalization.configure { source(sources) }
        }
    }

    val skipReleaseCheck = path == ":androidApp" && listOf("RELEASE_API_URL", "RELEASE_API_KEY").any {
        providers.gradleProperty(it).orNull.isNullOrBlank()
    }
    val detektChecks = tasks.withType<Detekt>().matching { task ->
        task.name != "detektAutoFix" &&
            !task.name.endsWith("SourceSet") &&
            !(skipReleaseCheck && task.name == "detektRelease")
    }
    detektAll.configure {
        dependsOn(detektChecks)
    }
    detektChecks.configureEach {
        val detektTask = this
        if (runningDetektAll) {
            config.setFrom(rootProject.files("gradle/detekt-no-console.yml", "default-detekt-config.yml"))
            doNotTrackState("Analysis failures are collected in memory and must not be cached as successful checks.")
            reportDetektFailures(detektFailures)
        }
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
