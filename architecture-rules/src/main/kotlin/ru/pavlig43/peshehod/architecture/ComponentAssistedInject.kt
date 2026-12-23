package ru.pavlig43.peshehod.architecture

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.RequiresAnalysisApi
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtClass

class ComponentAssistedInject(config: Config) :
    Rule(config, "Компонентам Decompose нужна аннотация @AssistedInject."),
    RequiresAnalysisApi {
    override fun visitClass(klass: KtClass) {
        super.visitClass(klass)
        if (klass.isComponent() && !klass.hasMetroAnnotation("AssistedInject")) {
            val message = "Добавьте @AssistedInject к классу ${klass.name}, чтобы Metro создал фабрику."
            report(Finding(Entity.atName(klass), message))
        }
    }
}
