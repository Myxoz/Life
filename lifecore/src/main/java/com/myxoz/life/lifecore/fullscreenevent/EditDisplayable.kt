package com.myxoz.life.lifecore.fullscreenevent

import kotlinx.serialization.Serializable

@Serializable
sealed interface EditDisplayable {
    @Serializable
    class ManualTransactions(val id: Long): EditDisplayable
    @Serializable
    class Todo(val id: Long): EditDisplayable
}