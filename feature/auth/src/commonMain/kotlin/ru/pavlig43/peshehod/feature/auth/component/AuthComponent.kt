package ru.pavlig43.peshehod.feature.auth.component

import androidx.compose.foundation.text.input.TextFieldState
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.childSlot
import com.arkivanov.decompose.router.slot.dismiss
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.lifecycle.doOnDestroy
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import ru.pavlig43.peshehod.feature.auth.data.AuthError
import ru.pavlig43.peshehod.feature.auth.data.AuthRepository
import ru.pavlig43.peshehod.feature.auth.data.toAuthError
import ru.pavlig43.utils.componentCoroutineScope
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/**
 * Управляет входом, регистрацией и сбросом пароля.
 *
 * Кнопки «Войти» и «Создать аккаунт» используют одни и те же поля [emailState] и [passwordState].
 * Для «Забыли пароль?» достаточно почты. Экран передаёт выбранное действие в [onHandleIntent].
 *
 * Код из письма и новый пароль пользователь вводит в Mbs. У каждой формы свой компонент
 * и свои поля. Какая форма сейчас открыта, можно узнать из [dialog].
 */
interface AuthComponent {

    /** Пока идёт запрос, экран показывает один индикатор загрузки поверх формы входа и открытого Mbs. */
    val authState: StateFlow<AuthState>

    /** Обрабатывает нажатие на основной форме. Пока идёт запрос, игнорирует новые нажатия. */
    fun onHandleIntent(authIntent: AuthIntent)

    /**
     * Экран вызывает этот метод перед запуском входа через Google.
     * Если вернулось `true`, экран запускает вход и передаёт результат в [onGoogleResult].
     * Если `false`, другой запрос уже идёт.
     */
    fun onGoogleSignInStarted(): Boolean

    /**
     * Снимает блокировку формы и обрабатывает результат входа через Google.
     * При успехе экран передаёт `null`, и компонент открывает главную.
     * Если пользователь закрыл окно Google, экран передаёт [AuthError.Cancelled].
     */
    fun onGoogleResult(error: AuthError?)

    val emailState: TextFieldState

    val passwordState: TextFieldState

    /**
     * Экран получает тип ошибки и подбирает текст на текущем языке.
     * Если до чтения пришло несколько ошибок, в канале останется только последняя.
     */
    val authErrorChannel: Flow<AuthError>

    /** Если `child == null`, Mbs закрыт. Иначе `child.instance` содержит компонент открытой формы. */
    val dialog: Value<ChildSlot<*, AuthMbsComponent>>
}

/** Действия на основной форме. Вход через Google экран запускает отдельно через ComposeAuth. */
sealed interface AuthIntent {
    data object Vk : AuthIntent

    /** Вход по почте и паролю в существующий аккаунт. */
    data object Cred : AuthIntent

    data object Register : AuthIntent
    data object ForgetPassword : AuthIntent

    data object SeeWithoutAuth : AuthIntent
}

/** Общее состояние запроса для экрана входа и всех его Mbs. */
sealed interface AuthState {
    data object Idle : AuthState
    data object Loading : AuthState
}

/**
 * Выбирает следующий шаг после ответа [AuthRepository].
 *
 * Одна и та же форма ввода кода ведёт в разные места.
 * - При регистрации верный код подтверждает почту и открывает главную.
 * - При сбросе пароля верный код открывает [NewPasswordComponent]. Главная откроется
 *   только после того, как пользователь сохранит новый пароль.
 *
 * @param onMainScreen открывает главную и убирает экран входа из истории переходов.
 * @param onGuestScreen открывает гостевой режим. Кнопка «Назад» вернёт пользователя к форме входа.
 */
@Suppress("TooManyFunctions")
@AssistedInject
class AuthComponentImpl(
    @Assisted componentContext: ComponentContext,
    @Assisted private val onMainScreen: () -> Unit,
    @Assisted private val onGuestScreen: () -> Unit,
    private val authRepository: AuthRepository,
) : AuthComponent,
    ComponentContext by componentContext {

    @AssistedFactory
    fun interface Factory {
        fun create(
            componentContext: ComponentContext,
            onMainScreen: () -> Unit,
            onGuestScreen: () -> Unit,
        ): AuthComponentImpl
    }

    private val coroutineScope = componentCoroutineScope()
    private val dialogNavigation = SlotNavigation<MbsConfig>()

    // Mbs при закрытии уничтожается. Для каждого вида письма экран входа помнит
    // последний адрес и время отправки, чтобы при открытии продолжить отсчёт.
    private var registrationCode: SentCode? = null
    private var passwordResetCode: SentCode? = null

    /**
     * Для обоих видов кода создаём [ConfirmCodeComponent]. По [MbsConfig] выбираем,
     * как проверить код и как запросить ещё одно письмо.
     *
     * После проверки кода сброса репозиторий хранит сессию восстановления отдельно.
     * Очистку привязываем к уничтожению [NewPasswordComponent], чтобы она сработала
     * и при закрытии формы кнопкой «Назад» или жестом.
     */
    override val dialog: Value<ChildSlot<*, AuthMbsComponent>> = childSlot(
        source = dialogNavigation,
        handleBackButton = true,
        serializer = MbsConfig.serializer(),
        childFactory = { config, context ->
            when (config) {
                is MbsConfig.ConfirmEmail -> ConfirmCodeComponent(
                    componentContext = context,
                    email = config.email,
                    onDismissClick = dialogNavigation::dismiss,
                    onConfirm = ::confirmEmail,
                    onResendCode = ::resendEmailConfirmationCode,
                    initialCodeSentAt = registrationCode?.sentAt ?: TimeSource.Monotonic.markNow(),
                )

                is MbsConfig.ForgetPassword -> ConfirmCodeComponent(
                    componentContext = context,
                    email = config.email,
                    onDismissClick = dialogNavigation::dismiss,
                    onConfirm = ::confirmPasswordReset,
                    onResendCode = ::sendPasswordResetCode,
                    initialCodeSentAt = passwordResetCode?.sentAt ?: TimeSource.Monotonic.markNow(),
                )

                MbsConfig.NewPassword -> {
                    context.doOnDestroy {
                        authRepository.cancelPasswordReset()
                    }
                    NewPasswordComponent(
                        componentContext = context,
                        onDismissClick = dialogNavigation::dismiss,
                        onSaveNewPassword = ::saveNewPassword,
                    )
                }
            }
        },
    )

    /**
     * Выполняет [request] в корутине той формы, которая его запустила.
     * Если запрос уже идёт, второе нажатие пропускаем, даже если экран ещё не успел
     * показать индикатор загрузки.
     *
     * После ответа проверяем, что корутина ещё активна. Например, если компонент ввода
     * кода уже уничтожен, поздний ответ не должен открыть форму нового пароля.
     *
     * При успехе вызываем [onSuccess], при ошибке передаём её тип в [authErrorChannel].
     * Например, если при повторной отправке кода пропала сеть, таймер не запустится
     * и пользователь сможет сразу запросить код ещё раз.
     *
     * В `finally` переводим [authState] в [AuthState.Idle], чтобы снять блокировку
     * даже при отмене запроса.
     */
    private suspend fun executeRequest(request: suspend () -> Result<Unit>, onSuccess: () -> Unit = {}) {
        if (!_authState.compareAndSet(AuthState.Idle, AuthState.Loading)) return
        try {
            val result = request()
            currentCoroutineContext().ensureActive()
            result.fold(
                onSuccess = { onSuccess() },
                onFailure = { cause ->
                    _authErrorChannel.send(cause.toAuthError())
                },
            )
        } finally {
            _authState.update { AuthState.Idle }
        }
    }

    private val _authState: MutableStateFlow<AuthState> = MutableStateFlow(AuthState.Idle)
    override val authState = _authState.asStateFlow()

    override val emailState = TextFieldState()
    override val passwordState = TextFieldState()

    private val _authErrorChannel = Channel<AuthError>(Channel.CONFLATED)
    override val authErrorChannel = _authErrorChannel.receiveAsFlow()

    override fun onHandleIntent(authIntent: AuthIntent) {
        if (_authState.value == AuthState.Loading) return
        when (authIntent) {
            AuthIntent.Cred -> tryEnterWithCred()
            AuthIntent.ForgetPassword -> requestPasswordReset()
            AuthIntent.Register -> tryRegister()
            AuthIntent.SeeWithoutAuth -> onGuestScreen()
            AuthIntent.Vk -> {}
        }
    }

    override fun onGoogleSignInStarted(): Boolean = _authState.compareAndSet(AuthState.Idle, AuthState.Loading)

    override fun onGoogleResult(error: AuthError?) {
        _authState.update { AuthState.Idle }
        if (error == null) {
            onMainScreen()
        } else {
            coroutineScope.launch { _authErrorChannel.send(error) }
        }
    }

    private fun validateCred(email: String, password: String): AuthError? = when {
        !email.isValidEmail() -> AuthError.InvalidEmail
        password.isEmpty() -> AuthError.EmptyPassword
        else -> null
    }

    private fun tryEnterWithCred() {
        coroutineScope.launch {
            val email = emailState.text.toString().trim()
            val password = passwordState.text.toString()

            val error = validateCred(email, password)

            if (error != null) {
                _authErrorChannel.send(error)
                return@launch
            }
            executeRequest(
                request = { authRepository.authWithCred(email, password) },
                onSuccess = onMainScreen,
            )
        }
    }

    /**
     * Если письмо уже отправили на эту почту и минута ещё не прошла, открываем ввод кода.
     * Регистрация продолжается с паролем из первого запроса, даже если поле успели изменить.
     */
    private fun tryRegister() {
        coroutineScope.launch {
            val email = emailState.text.toString().trim()
            val previous = registrationCode
            if (previous != null && previous.isResendBlockedFor(email)) {
                dialogNavigation.activate(MbsConfig.ConfirmEmail(previous.email))
                return@launch
            }

            val password = passwordState.text.toString()
            val error = validateCred(email, password)

            if (error != null) {
                _authErrorChannel.send(error)
                return@launch
            }
            executeRequest(
                request = { authRepository.register(email, password) },
                onSuccess = {
                    registrationCode = SentCode(email)
                    dialogNavigation.activate(MbsConfig.ConfirmEmail(email))
                },
            )
        }
    }

    private suspend fun confirmEmail(email: String, code: String) {
        if (code.isBlank()) {
            _authErrorChannel.send(AuthError.EmptyResetToken)
            return
        }
        executeRequest(
            request = { authRepository.confirmEmail(email, code) },
            onSuccess = {
                dialogNavigation.dismiss()
                onMainScreen()
            },
        )
    }

    /** Первое письмо отправляем при регистрации. Этот метод вызываем только по кнопке «Отправить ещё раз». */
    private suspend fun resendEmailConfirmationCode(email: String, onSuccess: (TimeMark) -> Unit) {
        executeRequest(
            request = { authRepository.resendEmailConfirmationCode(email) },
            onSuccess = {
                val sent = SentCode(email)
                registrationCode = sent
                onSuccess(sent.sentAt)
            },
        )
    }

    /** Запоминаем время и адрес последней успешной отправки, в том числе по кнопке «Отправить ещё раз». */
    private suspend fun sendPasswordResetCode(email: String, onSuccess: (TimeMark) -> Unit) {
        executeRequest(
            request = { authRepository.requestPasswordReset(email) },
            onSuccess = {
                val sent = SentCode(email)
                passwordResetCode = sent
                onSuccess(sent.sentAt)
            },
        )
    }

    /**
     * Если пользователь закрыл Mbs и снова нажал «Забыли пароль?» для того же адреса,
     * до конца отсчёта предлагаем ввести код из последнего письма. Новое письмо не запрашиваем.
     */
    private fun requestPasswordReset() {
        coroutineScope.launch {
            val email = emailState.text.toString().trim()
            if (!email.isValidEmail()) {
                _authErrorChannel.send(AuthError.InvalidEmail)
                return@launch
            }

            val previous = passwordResetCode
            if (previous != null && previous.isResendBlockedFor(email)) {
                dialogNavigation.activate(MbsConfig.ForgetPassword(previous.email))
                return@launch
            }

            sendPasswordResetCode(email) {
                dialogNavigation.activate(MbsConfig.ForgetPassword(email))
            }
        }
    }

    private suspend fun confirmPasswordReset(email: String, code: String) {
        if (code.isBlank()) {
            _authErrorChannel.send(AuthError.EmptyResetToken)
            return
        }
        executeRequest(
            request = { authRepository.confirmPasswordReset(email, code) },
            onSuccess = {
                // Код уже использован. Если пользователь закроет форму нового пароля, понадобится новый код.
                passwordResetCode = null
                dialogNavigation.activate(MbsConfig.NewPassword)
            },
        )
    }

    private suspend fun saveNewPassword(password: String, repeatPassword: String) {
        when {
            password.isEmpty() -> _authErrorChannel.send(AuthError.EmptyPassword)

            password != repeatPassword -> _authErrorChannel.send(AuthError.NotEqualPassword)

            else -> executeRequest(
                request = { authRepository.saveNewPassword(password) },
                onSuccess = onMainScreen,
            )
        }
    }
}


/**
 * Определяет, какой Mbs открыть и для чего нужен код.
 *
 * В [ConfirmEmail] и [ForgetPassword] сохраняем адрес из первого запроса.
 * Проверка кода и повторная отправка используют этот адрес, даже если текст
 * в поле почты на основной форме изменится.
 */
@Serializable
sealed interface MbsConfig {
    @Serializable
    data class ForgetPassword(val email: String) : MbsConfig

    @Serializable
    data class ConfirmEmail(val email: String) : MbsConfig

    @Serializable
    data object NewPassword : MbsConfig
}

/** Создаём после успешной отправки письма. Сам код знает только пользователь и сервер. */
private class SentCode(val email: String) {
    val sentAt = TimeSource.Monotonic.markNow()

    fun isResendBlockedFor(address: String): Boolean =
        email.equals(address, ignoreCase = true) && sentAt.resendSecondsLeft() > 0
}

private fun String.isValidEmail(): Boolean = Regex("""[^\s@]+@[^\s@.]+(?:\.[^\s@.]+)+""").matches(this)
