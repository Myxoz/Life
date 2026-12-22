package com.myxoz.life.todos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.storage.interfaces.TodoInterface

class TodoViewModel(todoInterface: TodoInterface, id: Long): ViewModel() {
    internal val todo = todoInterface.getTodo(id).subscribeToColdFlow(viewModelScope, null)
}