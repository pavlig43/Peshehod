package ru.pavlig43.peshehod.architecture

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.RequiresAnalysisApi
import dev.detekt.api.Rule
import org.jetbrains.kotlin.analysis.api.KaExperimentalApi
import org.jetbrains.kotlin.analysis.api.resolution.resolveSuccessfulSymbol
import org.jetbrains.kotlin.analysis.api.session.analyze
import org.jetbrains.kotlin.analysis.api.symbols.KaConstructorSymbol
import org.jetbrains.kotlin.analysis.api.symbols.containingDeclaration
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtClass

class ForbiddenComponentConstructor(config: Config) :
    Rule(config, "Создавайте компоненты через фабрики Metro."),
    RequiresAnalysisApi {
    @OptIn(KaExperimentalApi::class)
    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        if (expression.isPreview()) return

        val component = analyze(expression) {
            val constructor = expression.resolveSuccessfulSymbol() as? KaConstructorSymbol
            constructor?.containingDeclaration?.realPsi as? KtClass
        }
        if (component?.isComponent() == true) {
            report(
                Finding(
                    Entity.from(expression.calleeExpression ?: expression),
                    "Компонент ${component.name} создан через конструктор. Вызовите create у фабрики Metro.",
                ),
            )
        }
    }
}
