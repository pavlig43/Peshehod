package ru.pavlig43.peshehod.buildlogic

import org.gradle.api.GradleException
import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters
import java.util.concurrent.ConcurrentHashMap

abstract class DetektFailures : BuildService<BuildServiceParameters.None> {
    private val failures = ConcurrentHashMap<String, Pair<String, Throwable>>()

    fun record(task: String, message: String, failure: Throwable) {
        failures[task] = message to failure
    }

    fun combined(): GradleException? {
        if (failures.isEmpty()) return null
        val groups = failures.keys.sorted().groupBy { failures.getValue(it).first }
        val summary = groups.entries.joinToString("\n\n") { (message, tasks) ->
            "$message\n${tasks.joinToString()}"
        }
        return GradleException(summary).apply {
            failures.values.forEach { (_, cause) -> addSuppressed(cause) }
        }
    }
}

private val analysisFile = Regex("""Analyzing (.+?) led to an exception""")

internal fun detektFailureMessage(failure: Throwable): String? {
    val causes = generateSequence(failure) { it.cause }.toList()
    val file = causes.firstNotNullOfOrNull {
        analysisFile.find(it.message.orEmpty())?.groupValues?.get(1)
    }
    val frame = causes.asReversed().asSequence().flatMap { it.stackTrace.asSequence() }
        .firstOrNull { ".rules." in it.className || ".ruleset." in it.className }
    if (file == null && frame == null) return null

    val cause = causes.last()
    return buildString {
        if (file != null) append(file.substringAfterLast('/').substringAfterLast('\\')).append(" — ")
        append(if (frame?.className?.startsWith("com.pinterest.ktlint.") == true) "Сбой ktlint" else "Сбой Detekt")
        if (frame != null) append(" в ${frame.className.substringAfterLast('.')}.${frame.methodName}")
        if (file != null) appendLine().append(file)
        appendLine().append(cause.javaClass.simpleName)
        cause.message?.let { append(": ").append(it) }
    }
}
