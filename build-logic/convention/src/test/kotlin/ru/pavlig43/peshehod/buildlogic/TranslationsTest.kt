package ru.pavlig43.peshehod.buildlogic

import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class TranslationsTest {
    @get:Rule
    val resources = TemporaryFolder.builder().assureDeletion().build()

    private val english = """<string name="sign_in">Sign in</string>"""
    private val russian = """<string name="sign_in">Войти</string>"""

    private fun write(path: String, text: String) {
        val file = resources.root.resolve(path)
        file.parentFile.mkdirs()
        file.writeText(text)
    }

    private fun validate(en: String, ru: String) {
        write("values/strings.xml", "<resources>$en</resources>")
        write("values-ru/strings.xml", "<resources>$ru</resources>")
        checkXmlTranslations(resources.root)
    }

    private fun rejects(key: String, validate: () -> Unit) {
        val failure = assertThrows(RuntimeException::class.java) { validate() }
        assertTrue(failure.message, failure.message.orEmpty().contains(key))
    }

    @Test
    fun rejectsMissingTranslationsInEitherLanguage() {
        validate(english, russian)
        rejects("sign_in") { validate(english, "") }
        rejects("sign_in") { validate("", russian) }
    }

    @Test
    fun rejectsEmptyOrBlankText() {
        rejects("sign_in") { validate(english, russian.replace("Войти", " \n ")) }
        rejects("sign_in") { validate(english.replace("Sign in", ""), russian) }
    }

    @Test
    fun rejectsDuplicateKeysWithinOrAcrossFiles() {
        rejects("sign_in") { validate(english, russian + russian) }
        write("values/more.xml", "<resources>$english</resources>")
        rejects("sign_in") { validate(english, russian) }
    }

    @Test
    fun acceptsReorderedParametersButRejectsChangesToTypeIndexOrCount() {
        val en = english.replace("Sign in", "%1\$s — %2\$d%%")
        fun translated(value: String) = russian.replace("Войти", value)
        validate(en, translated("%2\$d%% — %1\$s"))
        for (invalid in listOf("%1\$d — %2\$d%%", "%1\$s — %3\$d%%", "%1\$s")) {
            rejects("sign_in") { validate(en, translated(invalid)) }
        }
    }

    @Test
    fun acceptsPercentInPlainText() {
        validate(english.replace("Sign in", "100% complete"), russian.replace("Войти", "Готово на 100%"))
    }

    @Test
    fun requiresAllPluralFormsForEachLanguage() {
        val en = mapOf("one" to "route", "other" to "routes")
        val ru = mapOf("one" to "маршрут", "few" to "маршрута", "many" to "маршрутов", "other" to "маршрута")
        fun plural(forms: Map<String, String>): String = forms.entries.joinToString(
            prefix = """<plurals name="route_count">""",
            separator = "",
            postfix = "</plurals>",
        ) { (quantity, noun) -> "<item quantity=\"$quantity\">%1\$d $noun</item>" }

        validate(plural(en), plural(ru))
        en.keys.forEach { rejects("route_count") { validate(plural(en - it), plural(ru)) } }
        ru.keys.forEach { rejects("route_count") { validate(plural(en), plural(ru - it)) } }
        rejects("route_count") { validate(plural(en), plural(ru).replaceFirst("%1\$d", "%1\$s")) }
        rejects("route_count") { validate(plural(en), plural(ru).replace("%1\$d маршрут<", "<")) }
    }

    @Test
    fun validatesIosNameAndPermissionMessages() {
        fun info(name: String, location: String, photos: String) = """
            "CFBundleDisplayName" = "$name";
            "NSLocationWhenInUseUsageDescription" = "$location";
            "NSPhotoLibraryUsageDescription" = "$photos";
        """.trimIndent()

        val ru = info("Пешеход", "Запись маршрута", "Выбор фото")
        fun validateIos(text: String) {
            write("ru.lproj/InfoPlist.strings", text)
            checkInfoPlist(resources.root)
        }

        write("en.lproj/InfoPlist.strings", info("Peshehod", "Record route", "Choose photos"))
        validateIos(ru)
        rejects("CFBundleDisplayName") { validateIos(ru.substringAfter('\n')) }
        rejects("NSPhotoLibraryUsageDescription") { validateIos(ru.replace("Выбор фото", "")) }
        rejects("NSLocationWhenInUseUsageDescription") { validateIos("$ru\n" + ru.lines()[1]) }
    }
}
