package com.myxoz.life.person.contactslist

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle

internal fun LazyListScope.ContactListItemHeader(title: String, bold: Boolean = false) {
    item {
        Text(
            title,
            Modifier
                .setMaxTabletWidth()
                .padding(top = 20.dp, bottom = 5.dp),
            style = TypoStyle(Theme.secondary, FontSize.LARGE, if(bold) FontFamily.Display else null)
        )
    }
}