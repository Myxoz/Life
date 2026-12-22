package com.myxoz.life.todos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.fullscreenevent.EditDisplayable
import com.myxoz.life.lifecore.fullscreenevent.FullScreenable
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.windowPadding
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle

@Composable
fun FullScreenTodo(todoViewModel: TodoViewModel){
    Column(
        Modifier
            .fillMaxSize()
            .background(Theme.background)
            .padding(windowPadding)
    ) {
        val rawTodo by todoViewModel.todo.collectAsState()
        val todo = rawTodo?.value ?: return@Column
        Text(todo.short, style = TypoStyle(Theme.primary, FontSize.MEDIUM))
        Text(todo.details.orEmpty(), style = TypoStyle(Theme.primary, FontSize.MEDIUM))
        val nav = LocalNavigation.current
        Box(
            Modifier
                .background(Theme.primary, CircleShape)
                .clip(CircleShape)
                .rippleClick{
                    nav.navigate(
                        NavPath.FullScreenSyncable(
                            FullScreenable.InitialEditing(
                                EditDisplayable.Todo(todo.id)
                            )
                        )
                    )
                }
                .padding(horizontal = 15.dp, vertical = 10.dp)
        ) {
            Text("Bearbeiten", style = TypoStyle(Theme.onPrimary, FontSize.MEDIUM))
        }
    }
}