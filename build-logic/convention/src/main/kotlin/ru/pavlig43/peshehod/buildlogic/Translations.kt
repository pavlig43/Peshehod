package ru.pavlig43.peshehod.buildlogic

import java.io.File
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

private val resourceKey = Regex("[a-z][a-z0-9]*(?:_[a-z0-9]+)*")
private val parameter = Regex("""%%|%(?:(\d+)\$)?([-#+0,(]*\d*(?:\.\d+)?[a-zA-Z@])""")
private val plistEntry = Regex("""\s*"(\w+)"\s*=\s*"((?:[^"\\]|\\.)*)"\s*;\s*""")
private val requiredPlistKeys = setOf(
    "CFBundleDisplayName", "NSLocationWhenInUseUsageDescription", "NSPhotoLibraryUsageDescription",
)

private data class Translation(val type: String, val parameters: List<String>)

private fun signature(value: String, context: String): List<String> {
    require(value.isNotBlank()) { "$context is empty" }
    var implicitIndex = 0
    return parameter.findAll(value).filter { it.value != "%%" }.map { match ->
        val (position, format) = match.destructured
        val index = position.ifEmpty { (++implicitIndex).toString() }
        "$index:$format"
    }.sorted().toList()
}

private fun compareTranslations(directory: File, en: Map<String, Translation>, ru: Map<String, Translation>) {
    val problems = buildList {
        for (key in en.keys + ru.keys) {
            when {
                key !in en -> add("$key missing in English")
                key !in ru -> add("$key missing in Russian")
                en[key] != ru[key] -> add("$key types or parameters differ: en=${en[key]}, ru=${ru[key]}")
            }
        }
    }
    check(problems.isEmpty()) { "$directory\n" + problems.joinToString("\n") }
}

internal fun checkInfoPlist(directory: File) {
    fun read(language: String): Map<String, Translation> = buildMap {
        val file = directory.resolve("$language.lproj/InfoPlist.strings")
        file.readLines().forEachIndexed { index, line ->
            if (line.isBlank() || line.trimStart().startsWith("//")) return@forEachIndexed
            val (key, value) = plistEntry.matchEntire(line)?.destructured
                ?: error("$file:${index + 1} invalid InfoPlist.strings entry")
            check(key !in this) { "$file duplicate key $key" }
            put(key, Translation("string", signature(value, "$file $key")))
        }
        check(keys.containsAll(requiredPlistKeys)) { "$file missing ${requiredPlistKeys - keys}" }
    }
    compareTranslations(directory, read("en"), read("ru"))
}

internal fun checkXmlTranslations(directory: File) {
    val parser = DocumentBuilderFactory.newInstance().apply {
        setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "")
        setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "")
    }.newDocumentBuilder()

    fun read(folder: String, quantities: Set<String>): Map<String, Translation> = buildMap {
        val values = directory.resolve(folder)
        check(values.resolve("strings.xml").isFile) { "$values/strings.xml missing" }
        for (file in values.listFiles().orEmpty().filter { it.extension == "xml" }) {
            val root = parser.parse(file).documentElement
            for (resource in root.elements()) {
                val type = resource.tagName
                if (type !in setOf("string", "plurals", "string-array")) continue
                val key = resource.getAttribute("name")
                val context = "$file $key"
                check(resourceKey.matches(key)) { "$context must be snake_case" }
                check(key !in this) { "$context duplicate key" }
                val parameters = when (type) {
                    "plurals" -> resource.pluralSignature(quantities, context)
                    "string-array" -> {
                        val items = resource.elements()
                        check(items.isNotEmpty()) { "$context is empty" }
                        items.map { signature(it.textContent, context).joinToString() }
                    }
                    else -> signature(resource.textContent, context)
                }
                put(key, Translation(type, parameters))
            }
        }
    }

    val en = read("values", setOf("one", "other"))
    val ru = read("values-ru", setOf("one", "few", "many", "other"))
    compareTranslations(directory, en, ru)
}

private fun Element.pluralSignature(required: Set<String>, context: String): List<String> {
    val forms = mutableMapOf<String, List<String>>()
    for (item in elements()) {
        val quantity = item.getAttribute("quantity")
        check(item.tagName == "item" && quantity.isNotEmpty()) { "$context invalid plural item" }
        check(quantity !in forms) { "$context duplicate quantity $quantity" }
        forms[quantity] = signature(item.textContent, "$context [$quantity]")
    }
    check(forms.keys.containsAll(required)) { "$context missing plural forms ${required - forms.keys}" }
    check(forms.values.distinct().size == 1) { "$context inconsistent plural parameters: $forms" }
    return forms.getValue("other")
}

private fun Element.elements(): List<Element> =
    (0 until childNodes.length).mapNotNull { childNodes.item(it) as? Element }
