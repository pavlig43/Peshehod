package ru.pavlig43.peshehod.feature.auth.component

import androidx.compose.foundation.text.input.TextFieldState
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.childSlot
import com.arkivanov.decompose.router.slot.dismiss
import com.arkivanov.decompose.value.Value
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.pavlig43.peshehod.feature.auth.data.AuthRepository
import ru.pavlig43.utils.componentCoroutineScope

interface AuthComponent {

    val authState: StateFlow<AuthState>
    val onMainScreen: () -> Unit

    val onGuestScreen: () -> Unit

    fun onHandleIntent(authIntent: AuthIntent)

    val mailState: TextFieldState

    val passwordState: TextFieldState

    val authErrorChannel: Flow<AuthError>

    val dialog: Value<ChildSlot<*, ForgetPasswordComponent>>
}

sealed interface AuthIntent {
    data object Google : AuthIntent
    data object Vk : AuthIntent
    data object Cred : AuthIntent
    data object Register : AuthIntent
    data object ForgetPassword : AuthIntent

    data object SeeWithoutAuth : AuthIntent
}

sealed interface AuthState {
    data object Idle : AuthState
    data object Loading : AuthState
}

@AssistedInject
class AuthComponentImpl(
    @Assisted componentContext: ComponentContext,
    @Assisted override val onMainScreen: () -> Unit,
    @Assisted override val onGuestScreen: () -> Unit,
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
    private val dialogNavigation = SlotNavigation<DialogMail>()
    override val dialog: Value<ChildSlot<*, ForgetPasswordComponent>> = childSlot(
        source = dialogNavigation,
        serializer = null,
        handleBackButton = true,
        childFactory = { configuration, context ->
            ForgetPasswordComponent(
                componentContext = context,
                mail = configuration.mail,
                savePassword = { savePassword(it) },
                onDismissClick = dialogNavigation::dismiss,
            )
        },
    )

    private fun savePassword(resetPasswordData: ResetPasswordData) {
        if (_authState.value == AuthState.Loading) return
        coroutineScope.launch {
            val [mail, password] = validateAndReturnCred(
                mail = resetPasswordData.mail,
                password = resetPasswordData.newPassword,
            ) ?: return@launch
            if (resetPasswordData.newPassword != resetPasswordData.repeatPassword) {
                _authErrorChannel.send(AuthError.NotEqualPassword)
                return@launch
            }
            if (resetPasswordData.token.isEmpty()) {
                _authErrorChannel.send(AuthError.EmptyResetToken)
                return@launch
            }

            _authState.update { AuthState.Loading }
            val result = try {
                authRepository.saveNewPassword(
                    mail = mail,
                    resetCode = resetPasswordData.token,
                    newPassword = password,
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (cause: Exception) {
                Result.failure(cause)
            } finally {
                _authState.update { AuthState.Idle }
            }
            result.fold(
                onSuccess = { onMainScreen() },
                onFailure = { cause ->
                    if (cause is CancellationException) throw cause
                    _authErrorChannel.send(cause.toAuthError())
                },
            )
        }
    }

    private val _authState: MutableStateFlow<AuthState> = MutableStateFlow(AuthState.Idle)
    override val authState = _authState.asStateFlow()

    override val mailState = TextFieldState()
    override val passwordState = TextFieldState()

    private val _authErrorChannel = Channel<AuthError>(Channel.CONFLATED)
    override val authErrorChannel = _authErrorChannel.receiveAsFlow()

    override fun onHandleIntent(authIntent: AuthIntent) {
        if (_authState.value == AuthState.Loading) return
        when (authIntent) {
            AuthIntent.Cred -> tryEnterWithCred()
            AuthIntent.ForgetPassword -> dialogNavigation.activate(DialogMail(mailState.text.toString()))
            AuthIntent.Google -> authWithSocial(authRepository::authWithGoogle)
            AuthIntent.Register -> tryRegister()
            AuthIntent.SeeWithoutAuth -> onGuestScreen()
            AuthIntent.Vk -> authWithSocial(authRepository::authWithVk)
        }
    }

    private suspend fun validateAndReturnCred(mail: String, password: String): Pair<String, String>? {
        val error = when {
            !mail.isValidMail() -> AuthError.InvalidEmail
            password.isEmpty() -> AuthError.EmptyPassword
            else -> null
        }
        if (error != null) {
            _authErrorChannel.send(error)
            return null
        }
        return mail to password
    }

    private fun tryEnterWithCred() {
        coroutineScope.launch {
            val [mail, password] = validateAndReturnCred(
                mail = mailState.text.toString(),
                password = passwordState.text.toString(),
            ) ?: return@launch
            _authState.update { AuthState.Loading }
            val result = try {
                authRepository.authWithCred(mail = mail, password = password)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (cause: Exception) {
                Result.failure(cause)
            } finally {
                _authState.update { AuthState.Idle }
            }
            result.fold(
                onSuccess = { onMainScreen() },
                onFailure = { cause ->
                    if (cause is CancellationException) throw cause
                    _authErrorChannel.send(cause.toAuthError())
                },
            )
        }
    }

    private fun tryRegister() {
        coroutineScope.launch {
            val [mail, password] = validateAndReturnCred(
                mail = mailState.text.toString(),
                password = passwordState.text.toString(),
            ) ?: return@launch
            _authState.update { AuthState.Loading }
            val result = try {
                authRepository.register(mail = mail, password = password)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (cause: Exception) {
                Result.failure(cause)
            } finally {
                _authState.update { AuthState.Idle }
            }
            result.fold(
                onSuccess = { onMainScreen() },
                onFailure = { cause ->
                    if (cause is CancellationException) throw cause
                    _authErrorChannel.send(cause.toAuthError())
                },
            )
        }
    }

    private fun authWithSocial(execute: suspend () -> Result<Unit>) {
        coroutineScope.launch {
            _authState.update { AuthState.Loading }
            val result = try {
                execute()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (cause: Exception) {
                Result.failure(cause)
            } finally {
                _authState.update { AuthState.Idle }
            }
            result.fold(
                onSuccess = { onMainScreen() },
                onFailure = { cause ->
                    if (cause is CancellationException) throw cause
                    _authErrorChannel.send(cause.toAuthError())
                },
            )
        }
    }
}

class ForgetPasswordComponent(
    componentContext: ComponentContext,
    mail: String,
    private val savePassword: (ResetPasswordData) -> Unit,
    val onDismissClick: () -> Unit,
) : ComponentContext by componentContext {

    val mailState = TextFieldState(mail)
    val tokenFromMail = TextFieldState()
    val newPassword = TextFieldState()
    val repeatPassword = TextFieldState()
    fun onSavePassword() {
        savePassword(
            ResetPasswordData(
                mail = mailState.text.toString(),
                token = tokenFromMail.text.toString(),
                newPassword = newPassword.text.toString(),
                repeatPassword = repeatPassword.text.toString(),
            ),
        )
    }
}

data class ResetPasswordData(val mail: String, val token: String, val newPassword: String, val repeatPassword: String)

data class DialogMail(val mail: String)

private fun String.isValidMail(): Boolean = Regex("""[^\s@]+@[^\s@.]+(?:\.[^\s@.]+)+""").matches(this)
