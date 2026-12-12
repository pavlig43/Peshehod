package ru.pavlig43.peshehod.buildlogic

import org.gradle.testfixtures.ProjectBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.concurrent.CompletionException

class DetektFailureTest {
    @Test
    fun mergesMatchingFailuresWithoutDroppingOtherRulesOrTraces() {
        val services = ProjectBuilder.builder().build().gradle.sharedServices
        val failures = services.registerIfAbsent("detektFailures", DetektFailures::class.java) {}.get()
        assertNull(failures.combined())
        failures.record(":app:detektMainAndroid", "A.kt RuleOne", IllegalStateException())
        failures.record(":app:detekt", "A.kt RuleOne", IllegalStateException())
        failures.record(":lib:detekt", "A.kt RuleTwo", IllegalArgumentException())

        val error = requireNotNull(failures.combined())
        assertEquals("A.kt RuleOne\n:app:detekt, :app:detektMainAndroid\n\nA.kt RuleTwo\n:lib:detekt", error.message)
        assertEquals(3, error.suppressed.size)
    }

    @Test
    fun keepsFileAndRuleTogetherAcrossNestedFailures() {
        val file = """C:\My project\src\Example.kt"""
        val cause = NoSuchElementException("Missing element").apply {
            stackTrace = arrayOf(
                StackTraceElement("com.pinterest.ktlint.ruleset.standard.rules.ExampleRule", "visit", "ExampleRule.kt", 37),
            )
        }
        val failure = IllegalStateException("Analyzing $file led to an exception.\nLocation: ...", CompletionException(cause))

        assertEquals(
            "Example.kt — Сбой ktlint в ExampleRule.visit\n$file\nNoSuchElementException: Missing element",
            detektFailureMessage(failure),
        )
    }

    @Test
    fun reportsFileWithoutGuessingRuleOrSourceLine() {
        val failure = IllegalStateException("Analyzing /src/build.gradle.kts led to an exception.", RuntimeException("Oops"))
        assertEquals(
            "build.gradle.kts — Сбой Detekt\n/src/build.gradle.kts\nRuntimeException: Oops",
            detektFailureMessage(failure),
        )
    }

    @Test
    fun leavesUnrelatedFailuresIntact() {
        assertNull(detektFailureMessage(IllegalArgumentException("Invalid configuration")))
    }
}
