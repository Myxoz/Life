package com.myxoz.life.lifecore.fullscreenevent

import kotlinx.serialization.Serializable

@Serializable
sealed interface FullScreenable {
    // TODO Implement this here
    // @Serializable
    // class Todo(val id: Long): FullScreenable
    // @Serializable
    // class ManualTransaction(val id: Long): FullScreenable
    @Serializable
    class Event(val id: Long): FullScreenable
    @Serializable
    class InitialEditing(val displayable: EditDisplayable? = null): FullScreenable
}
