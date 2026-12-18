package com.myxoz.life.transactions.overview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.myxoz.life.core.toLocalDate
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.fullscreenevent.EditDisplayable
import com.myxoz.life.lifecore.fullscreenevent.FullScreenable
import com.myxoz.life.lifeui.components.ActionBar
import com.myxoz.life.lifeui.modifiers.SCREENMAXWIDTH
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.windowPadding
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.BankingFormating.formatCents
import com.myxoz.life.presentation.R
import com.myxoz.life.presentation.time.formatDayTime
import com.myxoz.life.transactions.helper.resolveBank
import java.time.ZoneId

@Composable
fun TransactionOverview(transactionOverviewViewModel: TransactionOverviewViewModel) {
    val nav = LocalNavigation.current
    val transactionAtHand by transactionOverviewViewModel.transaction.collectAsState()
    val transaction = transactionAtHand ?: return
    val innerPadding = windowPadding
    val zone = remember { ZoneId.systemDefault() }
    val context = LocalContext.current
    Column(
        Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .weight(1f)
                .fillMaxWidth()
            ,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                Modifier
                    .widthIn(max = SCREENMAXWIDTH)
                    .fillMaxWidth(.9f)
                ,
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.Top)
            ) {
                Spacer(Modifier.height(innerPadding.calculateTopPadding()))
                Box(
                    Modifier
                        .padding(vertical = 50.dp)
                        .background(Theme.surfaceContainer, CircleShape)
                        .clip(CircleShape)
                        .rippleClick {
                            nav.navigate(NavPath.Transactions.Me)
                        }
                        .fillMaxWidth()
                        .padding(vertical = 20.dp)
                ) {
                    Text(
                        transaction.amount.formatCents(false) + " " + transaction.currency,
                        Modifier
                            .fillMaxWidth(),
                        color = if (transaction.amount > 0) OldColors.Transactions.PLUS else OldColors.Transactions.MINUS,
                        fontFamily = FontFamily.Display.family,
                        fontSize = FontSize.XXLARGE.size,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    if (transaction.amount < 0) "An" else "Von",
                    Modifier
                        .fillMaxWidth(),
                    style = TypoStyle(Theme.secondary, FontSize.LARGE),
                    textAlign = TextAlign.Center
                )
                Column(
                    Modifier
                        .align(Alignment.CenterHorizontally),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val resolvedBank by resolveBank(context, transactionOverviewViewModel.largeDataCache, transaction.iban)
                    val resolvedPerson by transactionOverviewViewModel.personWithIban.collectAsState(null)
                    BankCard(
                        transaction.displayName,
                        transaction.iban,
                        resolvedBank,
                        resolvedPerson
                    )
                    Text(
                        run {
                            val timestamp = transaction.displayTimestamp?.formatDayTime(zone).orEmpty()
                            val separator = if (timestamp.isNotEmpty()) " · " else ""
                            "${transaction.categorization}$separator$timestamp"
                        },
                        Modifier
                            .rippleClick(true) {
                                nav.openCalendarAt(
                                        transaction.timestamp.toLocalDate(zone)
                                )
                            }
                            .align(Alignment.End),
                        textAlign = TextAlign.End,
                        style = TypoStyle(Theme.secondary, FontSize.SMALL)
                    )
                }
                if (!transaction.bookingTime.isNullOrBlank()) {
                    Spacer(Modifier.height(40.dp))
                    TransactionEntry("Buchungsdatum", transaction.bookingTime.orEmpty())
                }
                if (!transaction.purpose.isNullOrBlank()) {
                    Spacer(Modifier)
                    TransactionEntry("Verwendungszweck", transaction.purpose.orEmpty())
                }
                Spacer(Modifier)
                PaymentSplit(transactionOverviewViewModel, transaction)
                // Uncomment when you need the weights
//            val props by produceState<DoubleArray?>(null) {
//                    val entity = transaction.entity
//                    val ts = transaction.resolveEffectiveDate()
//                    value = transactionViewModel.predictPaymentProbs(
//                        ReadBankingDao.BankingTrainingRow(
//                            entity.amountCents,
//                            ts,
//                            "(What we want to find out)",
//                            transactionViewModel.getLastTransactionIdBefore(ts)
//                        )
//                    )
//                }
//            Text(props?.withIndex()?.sortedByDescending { it.value }?.joinToString("\n") { "${transactionViewModel.paymentPredictor?.buckets[it.index]}: ${it.value}" }?:"", color = Theme.primary)
                Spacer(Modifier.height(innerPadding.calculateBottomPadding()))
            }
        }
        if(transaction.getStoredManualTransactionSyncable() != null) {
            Box(
                Modifier
                    .padding(vertical = 10.dp)
                    .setMaxTabletWidth()
            ) {
                ActionBar(
                    null,
                    null,
                    OldColors.Myxoz.MAIN,
                    {
                        val sync = transaction.getStoredManualTransactionSyncable() ?: return@ActionBar
                        nav.navigate(
                            NavPath.FullScreenSyncable(
                                FullScreenable.InitialEditing(
                                    EditDisplayable.ManualTransactions(sync.id)
                                )
                            )
                        )
                    }
                )  {
                    Text(
                        "Bearbeiten",
                        style = TypoStyle(Theme.primary, FontSize.LARGE)
                            .copy(fontWeight = FontWeight.W900)
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        painterResource(R.drawable.arrow_right),
                        "Continue",
                        tint = Theme.primary,
                        modifier = Modifier.height(20.dp)
                    )
                }
            }
        }
    }
}