package ru.pavlig43.peshehod.architecture

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.RequiresAnalysisApi
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtClass

class ComponentContextAssisted(config: Config) :
    Rule(config, "Параметру ComponentContext нужна аннотация @Assisted."),
    RequiresAnalysisApi {
    override fun visitClass(klass: KtClass) {
        super.visitClass(klass)
        if (!klass.isComponent()) return

        for (parameter in klass.constructorParameters()) {
            if (parameter.typeReference?.isComponentContext() == true && !parameter.hasMetroAnnotation("Assisted")) {
                val message = "Добавьте @Assisted к параметру ${parameter.name} типа ComponentContext."
                report(Finding(Entity.atName(parameter), message))
            }
        }
    }
}
