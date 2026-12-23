@file:OptIn(KaExperimentalApi::class)

package ru.pavlig43.peshehod.architecture

import org.jetbrains.kotlin.analysis.api.KaExperimentalApi
import org.jetbrains.kotlin.analysis.api.resolution.resolveSuccessfulSymbol
import org.jetbrains.kotlin.analysis.api.session.analyze
import org.jetbrains.kotlin.analysis.api.symbols.KaClassLikeSymbol
import org.jetbrains.kotlin.psi.KtAnnotated
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtClassOrObject
import org.jetbrains.kotlin.psi.KtElement
import org.jetbrains.kotlin.psi.KtParameter
import org.jetbrains.kotlin.psi.KtTypeReference
import org.jetbrains.kotlin.psi.psiUtil.parentsWithSelf

internal fun KtClass.isComponent(): Boolean =
    !isInterface() && !isPreview() && superTypeListEntries.any { it.typeReference?.isComponentContext() == true }

internal fun KtClass.constructorParameters(): List<KtParameter> =
    primaryConstructorParameters + secondaryConstructors.flatMap { it.valueParameters }

internal fun KtTypeReference.resolvedClass(): KtClass? = analyze(this) {
    resolveSuccessfulSymbol()?.realPsi as? KtClass
}

internal fun KtTypeReference.isComponentContext(): Boolean = analyze(this) {
    val type = resolveSuccessfulSymbol() as? KaClassLikeSymbol
    type?.classId?.asSingleFqName()?.asString() == "com.arkivanov.decompose.ComponentContext"
}

internal fun KtElement.isPreview(): Boolean = parentsWithSelf.filterIsInstance<KtAnnotated>().any { declaration ->
    val name = (declaration as? KtClassOrObject)?.name.orEmpty()
    name.startsWith("Preview") || name.endsWith("Preview") ||
        declaration.annotationEntries.any { it.shortName?.asString()?.startsWith("Preview") == true }
}

internal fun KtAnnotated.hasMetroAnnotation(name: String): Boolean = annotationEntries.any { annotation ->
    analyze(annotation) {
        val id = annotation.resolveSuccessfulSymbol()?.containingClassId
        id?.asSingleFqName()?.asString() == "dev.zacsweers.metro.$name"
    }
}
