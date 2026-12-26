import com.github.benmanes.gradle.versions.updates.DependencyUpdatesTask
import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.FailOnSeverity
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType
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

val architecturePlugins by configurations.creating {
    isCanBeConsumed = false
    isTransitive = false
}

val architectureLibraries by configurations.creating {
    isCanBeConsumed = false
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
        attribute(KotlinPlatformType.attribute, KotlinPlatformType.jvm)
    }
}

dependencies {
    detektPlugins(projects.localizationRules)
    architecturePlugins(projects.architectureRules)
    architectureLibraries(libs.decompose)
    architectureLibraries(libs.metro.runtime)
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

    @get:Internal
    abstract val architectureReport: RegularFileProperty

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
        var architectureFailed = false
        val findings = availableReports
            .flatMap { report ->
                val files = xmlFactory.newDocumentBuilder().parse(report).getElementsByTagName("file")
                buildList {
                    for (fileIndex in 0 until files.length) {
                        val file = files.item(fileIndex) as Element
                        val errors = file.getElementsByTagName("error")
                        for (errorIndex in 0 until errors.length) {
                            val error = errors.item(errorIndex) as Element
                            if (report == architectureReport.get().asFile && error.getAttribute("severity") == "error") {
                                architectureFailed = true
                            }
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
        check(!architectureFailed) { "Нарушены правила архитектуры. См. $report" }
    }
}

val detektAutoFix = tasks.register("detektAutoFix") {
    group = "formatting"
    description = "Runs Detekt auto-correction in every Kotlin module."
}

val prepareDetektAllReports = tasks.register<Delete>("prepareDetektAllReports") {
    mustRunAfter(detektAutoFix)
}
val detektFailures = gradle.sharedServices.registerIfAbsent("detektFailures", DetektFailures::class.java) {}
val runningDetektAll = gradle.startParameter.taskNames.any { it.substringAfterLast(':') == "detektAll" }

val architectureXml = layout.buildDirectory.file("reports/detekt/detektArchitecture.xml")
val architectureSources = files()
val detektArchitecture = tasks.register<Detekt>("detektArchitecture") {
    group = "verification"
    description = "Проверяет создание компонентов Decompose и фабрик Metro."
    setSource(architectureSources)
    include("**/*.kt")
    exclude("**/build/**", "**/generated/**", "**/ksp/**", "**/test/**", "**/*Test/**", "**/preview/**")
    pluginClasspath.setFrom(architecturePlugins)
    libraries.setFrom(architectureLibraries)
    jvmTarget.set(libs.versions.java)
    basePath.set(rootDir.absolutePath)
    config.setFrom("architecture-rules/detekt.yml")
    disableDefaultRuleSets.set(true)
    autoCorrect.set(false)
    ignoreFailures.set(false)
    failOnSeverity.set(FailOnSeverity.Error)
    reports {
        checkstyle.required.set(true)
        checkstyle.outputLocation.set(architectureXml)
    }
    mustRunAfter(prepareDetektAllReports)
    if (runningDetektAll) {
        // Сначала запишем общий отчёт, затем detektAll завершится с ошибкой.
        failOnSeverity.set(FailOnSeverity.Never)
        config.from("gradle/detekt-no-console.yml")
        doNotTrackState("Сбои анализа собираются в памяти для общего отчёта.")
        reportDetektFailures(detektFailures)
    }
}

tasks.named("check") { dependsOn(detektArchitecture) }
prepareDetektAllReports.configure { delete(architectureXml) }

val detektAll = tasks.register<DetektAllTask>("detektAll") {
    group = "verification"
    description = "Auto-corrects and checks non-test sources, including Android release when its API URL and key are set."
    dependsOn(detektAutoFix, prepareDetektAllReports, detektArchitecture)
    architectureReport.set(architectureXml)
    checkstyleReports.from(architectureReport)
    failures.set(detektFailures)
    usesService(detektFailures)
    sourceRoot.set(layout.projectDirectory)
    doNotTrackState("Print the findings and fail on analysis errors from this invocation.")
    outputFile.set(layout.buildDirectory.file("reports/detekt/detektAll.txt"))
}

val qualityPluginId = libs.plugins.pavlig43.quality.get().pluginId

subprojects {
    apply(plugin = qualityPluginId)

    val sources = layout.projectDirectory.dir("src")
    if (path == ":composeApp" || path == ":feature" || path.startsWith(":feature:")) {
        architectureSources.from(sources.dir("commonMain"))
    }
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
            !task.name.contains("Test") &&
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

tasks.register<Exec>("prepareAuthTests") {
    workingDir(rootDir)
    commandLine("python", "-X", "utf8", "auth-tests/local.py")
}

if (gradle.startParameter.taskNames.any { it.substringAfterLast(':') in setOf("authTests", "authAllTests") }) {
    listOf(":data:network", ":composeApp", ":feature:main").forEach { path ->
        project(path).tasks.withType<Test>().configureEach {
            if (name == "testAndroidHostTest") {
                filter.includeTestsMatching("*SessionRepositoryTest")
                filter.includeTestsMatching("*AuthNavigationTest")
                filter.includeTestsMatching("*ProfileExitTest")
                outputs.upToDateWhen { false }
                // The aggregate task checks the XML and fails after all groups have run.
                ignoreFailures = true
            }
        }
    }
}

mapOf("authTests" to "main", "authSocialTests" to "social", "authAllTests" to "all").forEach { (name, suite) ->
    tasks.register<Exec>(name) {
        group = "verification"
        description = "Run the $suite authentication suite on local Supabase and Pixel_9."
        dependsOn("prepareAuthTests", ":androidApp:assembleLocal", ":androidApp:assembleLocalAndroidTest")
        if (suite != "social") {
            dependsOn(
                ":data:network:testAndroidHostTest",
                ":composeApp:testAndroidHostTest",
                ":feature:main:testAndroidHostTest",
            )
        }
        workingDir(rootDir)
        commandLine("python", "-X", "utf8", "-u", "auth-tests/run.py", suite)
    }
}
