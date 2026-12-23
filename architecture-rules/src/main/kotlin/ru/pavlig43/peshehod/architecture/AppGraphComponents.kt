package ru.pavlig43.peshehod.architecture

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.RequiresAnalysisApi
import dev.detekt.api.Rule
import org.jetbrains.kotlin.analysis.api.session.analyze
import org.jetbrains.kotlin.analysis.api.symbols.findClass
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.psi.KtCallableDeclaration
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtTypeReference

class AppGraphComponents(config: Config) :
    Rule(config, "Дочерние компоненты и их фабрики не должны входить в AppGraph."),
    RequiresAnalysisApi {
    override fun visitClass(klass: KtClass) {
        super.visitClass(klass)
        if (klass.name != "AppGraph" || klass.isPreview()) return

        for (member in klass.declarations.filterIsInstance<KtCallableDeclaration>()) {
            val type = member.typeReference ?: continue
            if (type.isChildComponentOrFactory()) {
                report(
                    Finding(
                        Entity.atName(member),
                        "Уберите ${type.text} из AppGraph. Передайте фабрику в конструктор родителя через Metro.",
                    ),
                )
            }
        }
    }

    private fun KtTypeReference.isChildComponentOrFactory(): Boolean {
        val component = componentFactoryOwner() ?: resolvedClass() ?: return false
        return component.name != "DefaultRootComponent" && (component.isComponent() || component.isChildContract())
    }

    private fun KtClass.isChildContract(): Boolean {
        val contract = fqName?.takeIf { isInterface() && name?.endsWith("Component") == true } ?: return false
        val implementation = analyze(this) {
            findClass(ClassId.topLevel(FqName("${contract.asString()}Impl")))?.realPsi as? KtClass
        }
        return implementation?.isComponent() == true &&
            implementation.superTypeListEntries.any { it.typeReference?.resolvedClass() == this }
    }
}
