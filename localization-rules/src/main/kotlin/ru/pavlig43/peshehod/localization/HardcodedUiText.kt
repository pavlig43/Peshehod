package ru.pavlig43.peshehod.localization

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import dev.detekt.api.RuleSet
import dev.detekt.api.RuleSetId
import dev.detekt.api.RuleSetProvider
import org.jetbrains.kotlin.psi.KtAnnotationEntry
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtDeclaration
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtFunctionLiteral
import org.jetbrains.kotlin.psi.KtProperty
import org.jetbrains.kotlin.psi.KtStringTemplateExpression
import org.jetbrains.kotlin.psi.KtValueArgument
import org.jetbrains.kotlin.psi.psiUtil.parents

class LocalizationRuleSetProvider : RuleSetProvider {
    override val ruleSetId = RuleSetId("localization")

    override fun instance() = RuleSet(ruleSetId, listOf(::HardcodedUiText))
}

/**
 * Check literals at their declaration site too. Following only arguments of Text()
 * would miss values passed through component state, wrappers and other files.
 */
class HardcodedUiText(config: Config) : Rule(config, "UI text must come from localized resources.") {
    override fun visitStringTemplateExpression(expression: KtStringTemplateExpression) {
        super.visitStringTemplateExpression(expression)
        if (expression.entries.all { it.text.isBlank() } || expression.isTechnical()) return

        report(
            Finding(
                Entity.from(expression),
                "Move this text to English and Russian resources. Use resource parameters for substitutions.",
            ),
        )
    }

    @Suppress("CyclomaticComplexMethod", "LoopWithTooManyJumpStatements", "ReturnCount")
    private fun KtStringTemplateExpression.isTechnical(): Boolean {
        for (node in parents) {
            when (node) {
                is KtAnnotationEntry -> return true

                is KtFunctionLiteral -> continue

                is KtValueArgument -> {
                    val name = node.getArgumentName()?.asName?.asString()
                    if (name in textArguments) return false
                    if (name in technicalArguments) return true
                }

                is KtCallExpression -> {
                    val call = node.calleeExpression?.text
                    if (call in textCalls) return false
                    if (call in technicalCalls) return true
                }

                is KtDotQualifiedExpression -> {
                    if (node.receiverExpression.text in loggers) return true
                    val method = node.selectorExpression as? KtCallExpression
                    if (node.receiverExpression == this && method?.calleeExpression?.text == "toRegex") return true
                }

                is KtProperty -> return node.hasTechnicalName() || isUrl()

                is KtDeclaration -> break
            }
        }
        return isUrl()
    }

    private fun KtStringTemplateExpression.isUrl(): Boolean =
        entries.firstOrNull()?.text?.let { it.startsWith("https://") || it.startsWith("http://") } == true

    private fun KtProperty.hasTechnicalName(): Boolean {
        val normalized = name.orEmpty().replace(wordBoundary, "_").lowercase()
        return normalized.substringAfterLast('_') in technicalSuffixes ||
            normalized in technicalNames
    }

    private companion object {
        val textCalls = setOf(
            "Text",
            "BasicText",
            "Icon",
            "Image",
            "showSnackbar",
            "TextFieldState",
            "rememberTextFieldState",
        )
        val textArguments = setOf("text", "contentDescription", "label", "title", "hint", "placeholder", "actionLabel")
        val technicalCalls = setOf(
            "Regex", "testTag", "println", "getDatabasePath", "getSharedPreferences",
            "stringPreferencesKey", "booleanPreferencesKey", "intPreferencesKey", "longPreferencesKey",
        )
        val technicalArguments = setOf("key", "testTag", "url", "route")
        val loggers = setOf("Log", "Logger", "logger", "Timber")
        val wordBoundary = Regex("(?<=[a-z])(?=[A-Z])")
        val technicalSuffixes = setOf("key", "tag", "url", "regex", "pattern", "route", "endpoint")
        val technicalNames = setOf("database_name", "db_name", "serial_name", "api_path")
    }
}
