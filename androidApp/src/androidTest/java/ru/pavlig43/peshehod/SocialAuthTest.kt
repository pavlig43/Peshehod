package ru.pavlig43.peshehod

import android.os.Bundle
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Configurator
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import io.supabase.auth.auth
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import java.util.regex.Pattern

class SocialAuthTest {
    @get:Rule
    val ui = createAndroidComposeRule<MainActivity>()
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val device = UiDevice.getInstance(instrumentation)
    private val auth get() = (ui.activity.application as PeshehodApp).appGraph.client.auth
    private val current get() = auth.currentUserOrNull()?.id

    private fun button(provider: String) =
        (hasText("Sign in with $provider") or hasText("Войти через $provider")) and isEnabled()

    private fun ready(provider: String) {
        // Buttons remain enabled under LoadingDialog and while the provider owns the window.
        ui.waitUntil(20_000) {
            ui.onAllNodes(button(provider))
                .fetchSemanticsNodes(atLeastOneRootRequired = false).size == 1 &&
                ui.onAllNodes(isDialog()).fetchSemanticsNodes(atLeastOneRootRequired = false)
                    .isEmpty() &&
                device.currentPackageName == BuildConfig.APPLICATION_ID
        }
        ui.onNode(button(provider)).assertIsEnabled()
        check(current == null)
    }

    private fun signal(value: String) {
        instrumentation.sendStatus(2, Bundle().apply { putString("authStage", value) })
    }

    private fun blocked(reason: String): Nothing {
        signal(reason)
        assumeTrue(reason, false)
        error(reason)
    }

    @Suppress("ReturnCount", "CyclomaticComplexMethod")
    private fun choose(provider: String, windowOnly: Boolean = false, allowAutoLogin: Boolean = false): UiObject2? {
        ready(provider)
        Configurator.getInstance().waitForIdleTimeout = 300
        ui.onNode(button(provider)).performClick()
        ui.waitForIdle()
        val google = provider == "Google"
        val account = if (google) {
            Pattern.compile("""\S+@\S+\.\S+""")
        } else {
            Pattern.compile("(?iu)(Продолжить как .+|Continue as .+|Войти как .+|Log in as .+)")
        }
        val challenge =
            Pattern.compile("(?iu).*(password|пароль|подтвердите|verify your|enter code|введите код|SMS).*")
        repeat(24) {
            ui.mainClock.advanceTimeBy(250)
            Thread.sleep(250)
            if (google) {
                val accounts = device.findObjects(By.res("com.google.android.gms", "account_name"))
                if (accounts.size > 1) blocked("multiple")
                if (accounts.size == 1) return accounts.single()
            }
            val pkg = device.currentPackageName.orEmpty()
            if (pkg == BuildConfig.APPLICATION_ID) {
                if (current != null) {
                    if (allowAutoLogin) return null
                    blocked("automatic")
                }
                return@repeat
            }
            if (device.hasObject(By.text(challenge))) blocked("confirmation")
            val known = if (google) {
                pkg.contains("google.android.gms") || pkg.contains("credentialmanager")
            } else {
                pkg.contains("chrome") || pkg.startsWith("com.vkontakte.") || pkg.startsWith("com.vk.")
            }
            if (known) {
                if (!google && windowOnly) {
                    device.findObject(By.text("VK ID"))?.let { return it }
                }
                val options = device.findObjects(By.text(account))
                if (options.size > 1) blocked("multiple")
                if (options.size == 1) return options.single()
            }
        }
        blocked("chooser")
    }

    private fun login(provider: String): String {
        choose(provider, allowAutoLogin = true)?.click()
        repeat(80) {
            ui.mainClock.advanceTimeBy(250)
            Thread.sleep(250)
            val id = current
            if (id != null) {
                check(runBlocking { auth.retrieveUserForCurrentSession().id } == id)
                return id
            }
        }
        if (device.currentPackageName != BuildConfig.APPLICATION_ID) blocked("confirmation")
        error("Provider returned without a session")
    }

    private fun logout() {
        val profile = hasText("Profile") or hasText("Профиль")
        ui.waitUntil(10_000) { ui.onAllNodes(profile).fetchSemanticsNodes().size == 1 }
        ui.onNode(profile).performClick()
        val exit =
            hasClickAction() and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
        ui.waitUntil(10_000) { ui.onAllNodes(exit).fetchSemanticsNodes().size == 1 }
        ui.onNode(exit).performClick()
        ui.waitUntil(10_000) { current == null }
    }

    private fun scenario(provider: String, number: Int) {
        check(BuildConfig.APPLICATION_ID == "ru.pavlig43.peshehod.local")
        runBlocking { auth.awaitInitialization() }
        if (current != null) blocked("occupied")
        try {
            when (number) {
                1 -> {
                    val first = login(provider)
                    logout()
                    check(first == login(provider))
                }

                2 -> {
                    choose(provider)
                    device.pressBack()
                    val other = if (provider == "VK") "Google" else "VK"
                    ready(other)
                    val error = Pattern.compile("(?iu).*(error|ошибка|неизвестная ошибка).*")
                    check(!device.hasObject(By.text(error)))
                    choose(other, windowOnly = true)
                    device.pressBack()
                    ready(provider)
                }

                3 -> {
                    checkNotNull(choose(provider)).click()
                    ready(provider)
                    signal("retry")
                    val id = login(provider)
                    logout()
                    check(id == login(provider))
                }

                4 -> {
                    choose(provider, windowOnly = true)
                    // adb keeps running when the target and its instrumentation die together.
                    signal("external")
                    Thread.sleep(20_000)
                    error("Process did not stop")
                }
            }
        } finally {
            if (current != null) runBlocking { auth.signOut() }
        }
    }

    @Test
    fun google1() = scenario("Google", 1)

    @Test
    fun google2() = scenario("Google", 2)

    @Test
    fun google3() = scenario("Google", 3)

    @Test
    fun google4() = scenario("Google", 4)

    @Test
    fun vk1() = scenario("VK", 1)

    @Test
    fun vk2() = scenario("VK", 2)

    @Test
    fun vk3() = scenario("VK", 3)

    @Test
    fun vk4() = scenario("VK", 4)
}
