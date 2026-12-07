package ru.pavlig43.peshehod.feature.auth.component

import com.arkivanov.decompose.ComponentContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

interface AuthComponent {
    fun onMainScreen()

    fun onGuestScreen()
}

sealed class AuthIntent {
    data object Google : AuthIntent()
    data object Vk : AuthIntent()
    data object Cred : AuthIntent()
    data object Register : AuthIntent()
    data object ForgetPassword : AuthIntent()

    data object SeeWithoutAuth: AuthIntent()
}

sealed class AuthState {
    data object Idle : AuthState()
    data object Loading : AuthState()

}

sealed class Action {

}

sealed class AuthError {
    data object InvalidCred : AuthError()
    data object NetworkError : AuthError()
    data object SocialSignIn : AuthError()
    data object UnknownError : AuthError()

}

class AuthComponentImpl(
    componentContext: ComponentContext
) : AuthComponent, ComponentContext by componentContext {

    private val _authErrorChannel = Channel<AuthError>(Channel.BUFFERED)
    val authErrorFlow = _authErrorChannel.receiveAsFlow()

    fun onHandleIntent(authIntent: AuthIntent) {
        TODO("Not yet implemented")
    }

    override fun onMainScreen() {
        TODO("Not yet implemented")
    }

    override fun onGuestScreen() {
        TODO("Not yet implemented")
    }
}



