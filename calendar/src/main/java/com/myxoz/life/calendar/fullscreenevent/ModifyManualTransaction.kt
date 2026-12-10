package com.myxoz.life.calendar.fullscreenevent

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.myxoz.life.calendar.CalendarSuper.CalendarEventState.Editing.EditingSyncable.EditingManualTransaction
import com.myxoz.life.core.nullIfEmpty
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.InputField
import com.myxoz.life.lifeui.reusedcompose.rippleClick
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.lifeui.visualtransformation.MoneyBasedVisualTransformation
import com.myxoz.life.presentation.R

@Composable
internal fun ModifyManualTransaction(editingManualTransaction: EditingManualTransaction) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
        ,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val color by animateColorAsState(if(editingManualTransaction.isNegative) OldColors.Transactions.MINUS else OldColors.Transactions.PLUS)
        Box(
            Modifier
                .clip(CircleShape)
                .background(color)
                .rippleClick{
                    editingManualTransaction.isNegative = !editingManualTransaction.isNegative
                }
                .aspectRatio(1f)
                .fillMaxHeight(.5f)
                .height(0.dp)
        ) {
            androidx.compose.animation.AnimatedVisibility(!editingManualTransaction.isNegative, enter = scaleIn(), exit = scaleOut()) {
                Icon(painterResource(R.drawable.add), "Positive", Modifier.fillMaxSize(), Theme.onPrimaryContainer)
            }
            androidx.compose.animation.AnimatedVisibility(editingManualTransaction.isNegative, enter = scaleIn(), exit = scaleOut()) {
                Icon(painterResource(R.drawable.minus), "Negative", Modifier.fillMaxSize(), Theme.onPrimaryContainer)
            }
        }
        BasicTextField(
            editingManualTransaction.amountCents,
            {
                editingManualTransaction.amountCents = it
            },
            Modifier.weight(1f),
            singleLine = true,
            textStyle = TypoStyle(color, FontSize.XLARGE, FontFamily.Display).copy(textAlign = TextAlign.End),
            visualTransformation = MoneyBasedVisualTransformation(),
            cursorBrush = SolidColor(color)
        )
    }
    InputField(editingManualTransaction.name.nullIfEmpty(), "Empfänger") {
        editingManualTransaction.name = it
    }
    InputField(editingManualTransaction.purpose.nullIfEmpty(), "Verwendungszweck") {
        editingManualTransaction.purpose = it
    }
}
