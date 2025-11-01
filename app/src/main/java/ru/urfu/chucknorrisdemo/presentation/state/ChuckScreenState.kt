package ru.urfu.chucknorrisdemo.presentation.state

import ru.urfu.chucknorrisdemo.domain.model.Joke

sealed class LoadingState {
    object Idle : LoadingState()
    object Loading : LoadingState()
    data class Success(val joke: Joke?) : LoadingState()
    data class Error(val message: String) : LoadingState()
}