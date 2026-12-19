package ru.pavlig43.peshehod.feature.auth.component

import androidx.compose.foundation.text.input.TextFieldState
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.instancekeeper.getOrCreateSimple
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesBinding
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.pavlig43.peshehod.data.network.MessageManager
import ru.pavlig43.peshehod.feature.auth.data.AuthError
import ru.pavlig43.peshehod.feature.auth.data.AuthMessage
import ru.pavlig43.peshehod.feature.auth.data.AuthRepository
import ru.pavlig43.peshehod.feature.auth.data.toAuthError
import ru.pavlig43.utils.componentCoroutineScope
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/** Управляет входом по ссылке из письма, входом через Google и переходом в гостевой режим. */
interface AuthComponent {

    /** Пока идёт запрос, экран показывает индикатор загрузки. */
    val authState: StateFlow<AuthState>

    /**
     * Запрашивает письмо для адреса из [emailState].
     * В течение минуты после отправки повторное нажатие лишь напоминает проверить почту.
     */
    fun sendMagicLink()

    /**
     * Экран вызывает этот метод перед запуском входа через Google.
     * Если вернулось `true`, экран запускает вход и передаёт результат в [onGoogleResult].
     * Если `false`, другой запрос уже идёт.
     */
    fun onGoogleSignInStarted(): Boolean

    /**
     * Снимает блокировку формы и обрабатывает результат входа через Google.
     * При успехе экран передаёт `null`. Главную откроет RootComponent по состоянию сессии.
     * Если пользователь закрыл окно Google, экран передаёт [AuthError.Cancelled].
     */
    fun onGoogleResult(error: AuthError?)

    val emailState: TextFieldState

    val onGuestScreen: () -> Unit

    fun interface Factory {
        fun create(componentContext: ComponentContext, onGuestScreen: () -> Unit): AuthComponent
    }
}

/** Состояние запроса на экране входа. */
sealed interface AuthState {
    data object Idle : AuthState
    data object Loading : AuthState
}

/**
 * @param onGuestScreen открывает гостевой режим. Кнопка «Назад» вернёт пользователя к форме входа.
 */
@AssistedInject
class AuthComponentImpl(
    @Assisted componentContext: ComponentContext,
    @Assisted override val onGuestScreen: () -> Unit,
    private val authRepository: AuthRepository,
    private val messageManager: MessageManager,
) : AuthComponent,
    ComponentContext by componentContext {

    @ContributesBinding(AppScope::class)
    @AssistedFactory
    fun interface Factory : AuthComponent.Factory {
        override fun create(componentContext: ComponentContext, onGuestScreen: () -> Unit): AuthComponentImpl
    }

    private val coroutineScope = componentCoroutineScope()

    private val _authState: MutableStateFlow<AuthState> = MutableStateFlow(AuthState.Idle)
    override val authState = _authState.asStateFlow()

    /** При повороте экрана сохраняем введённый адрес. */
    override val emailState = instanceKeeper.getOrCreateSimple(key = "emailState") { TextFieldState() }

    /** Время успешной отправки для каждого адреса. Поворот экрана не сбрасывает паузу. */
    private val pendingEmails = instanceKeeper.getOrCreateSimple(key = "pendingEmails") {
        mutableMapOf<String, TimeMark>()
    }

    override fun onGoogleSignInStarted(): Boolean = _authState.compareAndSet(AuthState.Idle, AuthState.Loading)

    override fun onGoogleResult(error: AuthError?) {
        _authState.update { AuthState.Idle }
        if (error != null) {
            coroutineScope.launch { messageManager.sendMessage(error) }
        }
    }

    /**
     * Проверяет адрес и не запускает второй запрос, пока идёт первый.
     * После успешной отправки запоминает адрес на 60 секунд. Регистр букв не учитывает.
     * При повторном нажатии за это время напоминает проверить почту.
     */
    @Suppress("ReturnCount")
    override fun sendMagicLink() {
        val email = emailState.text.toString().trim()
        if (!email.isValidEmail()) {
            coroutineScope.launch { messageManager.sendMessage(AuthError.InvalidEmail) }
            return
        }
        val key = email.lowercase()
        pendingEmails.entries.removeAll { it.value.elapsedNow() >= 60.seconds }
        if (key in pendingEmails) {
            coroutineScope.launch { messageManager.sendMessage(AuthMessage.CheckEmail) }
            return
        }
        if (!_authState.compareAndSet(AuthState.Idle, AuthState.Loading)) return
        coroutineScope.launch {
            val message = try {
                authRepository.sendMagicLink(email).fold(
                    onSuccess = {
                        pendingEmails[key] = TimeSource.Monotonic.markNow()
                        AuthMessage.CheckEmail
                    },
                    onFailure = { it.toAuthError() },
                )
            } finally {
                _authState.update { AuthState.Idle }
            }
            messageManager.sendMessage(message)
        }
    }
}

private fun String.isValidEmail(): Boolean = Regex("""[^\s@]+@[^\s@.]+(?:\.[^\s@.]+)+""").matches(this)
