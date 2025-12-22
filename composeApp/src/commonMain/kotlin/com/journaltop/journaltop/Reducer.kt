package com.journaltop.journaltop

import io.ktor.http.ContentType

sealed interface Action {
    data class SendMessage(val message: ContentType.Message) : Action
}

data class State(
    val messages: List<ContentType.Message> = emptyList()
)

fun chatReducer(state: State, action: Action): State =
    when (action) {
        is Action.SendMessage -> {
            state.copy(
                messages = (state.messages + action.message).takeLast(100)
            )
        }
    }
