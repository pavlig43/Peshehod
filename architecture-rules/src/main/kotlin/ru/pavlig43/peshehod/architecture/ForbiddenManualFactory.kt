package ru.pavlig43.peshehod.architecture

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.RequiresAnalysisApi
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtClassOrObject
import org.jetbrains.kotlin.psi.KtNamedFunction

class ForbiddenManualFactory(config: Config) :
    Rule(config, "Фабрики компонентов должен создавать Metro."),
    RequiresAnalysisApi {
    override fun visitClass(klass: KtClass) {
        super.visitClass(klass)
        if (!klass.isComponent()) return

        for (factory in klass.declarations.filterIsInstance<KtClassOrObject>()) {
            if (factory.isFactoryFor(klass)) {
                report(
                    Finding(
                        Entity.atName(factory),
                        "Удалите фабрику ${factory.name}. Metro создаст ${klass.name}.Factory по @AssistedInject.",
                    ),
                )
            }
        }
    }

    private fun KtClassOrObject.isFactoryFor(component: KtClass): Boolean {
        if (hasMetroAnnotation("DependencyGraph.Factory") || isPreview()) return false
        val factory = name == "Factory" || hasMetroAnnotation("AssistedFactory")
        return declarations.filterIsInstance<KtNamedFunction>().any { function ->
            (factory || function.name == "create") && function.typeReference?.resolvedClass() == component
        }
    }
}
