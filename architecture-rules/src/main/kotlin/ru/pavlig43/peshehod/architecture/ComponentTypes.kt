@file:OptIn(KaExperimentalApi::class)

package ru.pavlig43.peshehod.architecture

import org.jetbrains.kotlin.analysis.api.KaExperimentalApi
import org.jetbrains.kotlin.analysis.api.resolution.resolveSuccessfulSymbol
import org.jetbrains.kotlin.analysis.api.session.analyze
import org.jetbrains.kotlin.analysis.api.symbols.findClass
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.name.Name
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtNullableType
import org.jetbrains.kotlin.psi.KtTypeReference
import org.jetbrains.kotlin.psi.KtUserType

private fun KtTypeReference.userType(): KtUserType? =
    ((typeElement as? KtNullableType)?.innerType ?: typeElement) as? KtUserType

// Репозиторий может быть объявлен в :data за пределами проверяемых исходников.
internal fun KtTypeReference.isRepository(): Boolean {
    val type = userType() ?: return false
    val name = resolvedClass()?.name ?: type.importedName().substringAfterLast('.')
    return name.endsWith("Repository") || name.endsWith("RepositoryImpl")
}

private fun KtUserType.importedName(): String {
    val prefix = qualifier
    if (prefix != null) return "${prefix.importedName()}.$referencedName"
    val imported = containingKtFile.importDirectives.mapNotNull { it.importPath }
        .singleOrNull { !it.isAllUnder && it.importedName?.asString() == referencedName }
    return imported?.fqName?.asString() ?: referencedName.orEmpty()
}

// Metro создаёт Factory при компиляции. В исходниках можно разрешить сам класс компонента.
internal fun KtTypeReference.componentFactoryOwner(): KtClass? {
    val type = userType()
    val name = type?.importedName().orEmpty()
    if (type == null || !name.endsWith(".Factory")) return null

    val owner = analyze(this) {
        val qualifier = type.qualifier?.resolveSuccessfulSymbol()
        val path = name.removeSuffix(".Factory")
        val fqName = if ('.' in path) FqName(path) else containingKtFile.packageFqName.child(Name.identifier(path))
        (qualifier ?: findClass(ClassId.topLevel(fqName)))?.realPsi as? KtClass
    }
    return owner?.takeIf { it.isComponent() }
}
