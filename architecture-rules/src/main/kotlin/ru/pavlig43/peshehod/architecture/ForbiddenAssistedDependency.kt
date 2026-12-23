package ru.pavlig43.peshehod.architecture

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.RequiresAnalysisApi
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtClass

class ForbiddenAssistedDependency(config: Config) :
    Rule(config, "Репозитории и фабрики компонентов должен передавать Metro."),
    RequiresAnalysisApi {
    override fun visitClass(klass: KtClass) {
        super.visitClass(klass)
        if (!klass.isComponent()) return

        for (parameter in klass.constructorParameters()) {
            val type = parameter.typeReference ?: continue
            if (parameter.hasMetroAnnotation("Assisted") &&
                (type.isRepository() || type.componentFactoryOwner() != null)
            ) {
                report(
                    Finding(
                        Entity.atName(parameter),
                        "Уберите @Assisted у параметра ${parameter.name}. Metro передаст зависимость ${type.text} сам.",
                    ),
                )
            }
        }
    }
}
