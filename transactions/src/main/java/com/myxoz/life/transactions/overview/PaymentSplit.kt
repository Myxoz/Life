package com.myxoz.life.transactions.overview

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifeui.components.EditToTickAndDiscard
import com.myxoz.life.lifeui.modifiers.matchInstrinsicHeight
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.lifeui.visualtransformation.MoneyBasedVisualTransformation
import com.myxoz.life.presentation.BankingFormating.formatCents
import com.myxoz.life.presentation.R
import com.myxoz.life.storage.api.helper.MixedBankingEntity
import com.myxoz.life.storage.api.syncables.PersonSyncable
import com.myxoz.life.storage.api.syncables.additionals.TransactionSplitPart
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
internal fun PaymentSplit(transactionOverviewViewModel: TransactionOverviewViewModel, transaction: MixedBankingEntity) {
    Column(
        Modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val editingSplits by transactionOverviewViewModel.editingSplit.collectAsState()
        val isEditing = editingSplits != null
        val splits by transactionOverviewViewModel.split.collectAsState()
        val displaySplitParts = editingSplits?.splits ?: splits?.parts ?: return // Else nothing has yet loaded
        val coroutineScope = rememberCoroutineScope()
        val nav = LocalNavigation.current
        val mePart = remember(transaction, displaySplitParts) {
            transaction.amount - (displaySplitParts.sumOf { it.amount })
        }
        Row(
            Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Aufteilung (${if(transaction.amount <= 0) "Schuldet mir" else "Schulde ich"})", style = TypoStyle(Theme.primary, FontSize.LARGE))
            EditToTickAndDiscard(
                isEditing,
                FontSize.LARGE.size.toDp() + 5.dp,
                10.dp,
                {
                    coroutineScope.launch {
                        transactionOverviewViewModel.saveAndSyncSplit()
                    }
                },
                {
                    transactionOverviewViewModel.discard()
                }
            ) {
                transactionOverviewViewModel.startEditing()
            }
        }
        Spacer(Modifier.height(10.dp))
        Column(
            Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            displaySplitParts.forEachIndexed { index, part ->
                key(part.person) {
                    Row(
                        Modifier
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val person by transactionOverviewViewModel.personWithIban.collectAsState(null)
                        Row(
                            Modifier
                                .height(IntrinsicSize.Min)
                            ,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AnimatedVisibility(isEditing) {
                                Icon(
                                    painterResource(R.drawable.close),
                                    "Remove",
                                    Modifier
                                        .padding(end = 10.dp)
                                        .matchInstrinsicHeight(.5f)
                                        .rippleClick{
                                            editingSplits?.splits?.removeAt(index)
                                }, Theme.secondary)
                            }
                            Text(
                                person?.name ?: "Lädt...",
                                Modifier
                                    .clip(CircleShape)
                                    .rippleClick{
                                        nav.navigate(NavPath.Menu.Contacts.SpecificPerson.FullScreen(part.person))
                                    }
                                ,
                                style = TypoStyle(Theme.secondary, FontSize.MEDIUM)
                            )
                        }
                        var enteredText by remember { mutableStateOf(abs(part.amount).toString()) }
                        if(isEditing) {
                            BasicTextField(
                                enteredText,
                                {
                                    enteredText = it.trimStart('0')
                                    val oldList = editingSplits?.splits ?: return@BasicTextField
                                    val oldPart = oldList.getOrNull(index) ?: return@BasicTextField
                                    oldList[index] = oldPart.copy(amount = (if(transaction.amount < 0) -1 else 1) * (it.toIntOrNull() ?: 0))
                                },
                                textStyle = TypoStyle(Theme.secondary, FontSize.MEDIUM).copy(textAlign = TextAlign.End),
                                singleLine = true,
                                visualTransformation = MoneyBasedVisualTransformation
                            )
                        } else {
                            Text(
                                MoneyBasedVisualTransformation.toTransformed(abs(part.amount).toString()),
                                style = TypoStyle(Theme.secondary, FontSize.MEDIUM).copy(textAlign = TextAlign.End)
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        AnimatedVisibility(isEditing) {
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(Theme.primaryContainer)
                    .rippleClick {
                        nav.navigateForResult<PersonSyncable>(NavPath.Menu.Contacts.List) {
                            val old = editingSplits?.splits ?: return@navigateForResult
                            old.add(TransactionSplitPart(
                                it.id,
                                if(old.isEmpty()) transaction.amount else 0
                            ))
                        }
                    }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text("+ Auswählen", style = TypoStyle(Theme.onPrimaryContainer, FontSize.MEDIUM))
            }
        }
        Spacer(Modifier.height(10.dp))
        if(!editingSplits?.splits.isNullOrEmpty()) {
            HorizontalDivider(color = Theme.outlineVariant)
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    Modifier
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(painterResource(R.drawable.arrow_right), "Results", Modifier.matchInstrinsicHeight(), Theme.secondary)
                    Text("Ich", style = TypoStyle(Theme.secondary, FontSize.MEDIUM))
                }
                Text(mePart.formatCents(), style = TypoStyle(Theme.secondary, FontSize.MEDIUM))
            }
        }
    }
}
