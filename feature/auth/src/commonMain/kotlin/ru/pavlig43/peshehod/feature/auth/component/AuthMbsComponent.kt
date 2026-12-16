package ru.pavlig43.peshehod.feature.auth.component

import androidx.compose.foundation.text.input.TextFieldState
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.doOnCreate
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.pavlig43.utils.componentCoroutineScope
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

sealed interface AuthMbsComponent {
    val onDismissClick: () -> Unit
}

private const val RESEND_CODE_INTERVAL = 60

/** Через 20 секунд после отправки останется 40, даже если часть этого времени Mbs был закрыт. */
internal fun TimeMark.resendSecondsLeft(): Int =
    (RESEND_CODE_INTERVAL - this.elapsedNow().inWholeSeconds).coerceAtLeast(0).toInt()

/**
 * Хранит введённый код и показывает, сколько секунд осталось до повторной отправки.
 *
 * @param initialCodeSentAt время последней отправки письма. Например, если закрыть Mbs
 * сразу после отправки и открыть через 20 секунд, на таймере останется 40 секунд.
 * @param onResendCode запрашивает новое письмо. Второй аргумент — функция, которую родитель
 * вызывает с новой отметкой времени только после успешного ответа сервера.
 */
class ConfirmCodeComponent(
    componentContext: ComponentContext,
    val email: String,
    override val onDismissClick: () -> Unit,
    private val onConfirm: suspend (String, String) -> Unit,
    private val onResendCode: suspend (String, (TimeMark) -> Unit) -> Unit,
    initialCodeSentAt: TimeMark = TimeSource.Monotonic.markNow(),
) : ComponentContext by componentContext,
    AuthMbsComponent {

    private val coroutineScope = componentCoroutineScope()
    val codeState = TextFieldState()

    private val _resendSeconds = MutableStateFlow(initialCodeSentAt.resendSecondsLeft())
    val resendSeconds = _resendSeconds.asStateFlow()

    init {
        lifecycle.doOnCreate {
            startCodeTimer(initialCodeSentAt)
        }
    }

    /** При повторном открытии Mbs считаем остаток от момента отправки письма. */
    private fun startCodeTimer(sentAt: TimeMark) {
        _resendSeconds.update { sentAt.resendSecondsLeft() }
        coroutineScope.launch {
            while (_resendSeconds.value > 0) {
                // Если корутина проснётся через несколько секунд, сразу покажем верный остаток.
                delay(1.seconds)
                _resendSeconds.update { sentAt.resendSecondsLeft() }
            }
        }
    }

    fun confirmCode() {
        val code = codeState.text.toString().trim()
        coroutineScope.launch {
            onConfirm(email, code)
        }
    }

    fun resendCode() {
        if (_resendSeconds.value > 0) return
        coroutineScope.launch {
            // При ошибке родитель не вызовет startCodeTimer, и кнопку можно нажать снова.
            onResendCode(email, ::startCodeTimer)
        }
    }
}

class NewPasswordComponent(
    componentContext: ComponentContext,
    override val onDismissClick: () -> Unit,
    private val onSaveNewPassword: suspend (String, String) -> Unit,
) : AuthMbsComponent,
    ComponentContext by componentContext {
    private val coroutineScope = componentCoroutineScope()
    val newPassword = TextFieldState()
    val repeatPassword = TextFieldState()

    fun saveNewPassword() {
        coroutineScope.launch {
            onSaveNewPassword(newPassword.text.toString(), repeatPassword.text.toString())
        }
    }
}
