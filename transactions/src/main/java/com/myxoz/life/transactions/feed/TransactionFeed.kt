package com.myxoz.life.transactions.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.myxoz.life.core.minus
import com.myxoz.life.lifeui.components.BankingEntryComposable
import com.myxoz.life.lifeui.components.LifeProgressIndicator
import com.myxoz.life.lifeui.modifiers.boxShadow
import com.myxoz.life.lifeui.modifiers.edgeToEdgeGradient
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.rememberLastValidNonNull
import com.myxoz.life.lifeui.reusedcompose.windowPadding
import com.myxoz.life.lifeui.time.updatingToday
import com.myxoz.life.transactions.R
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun TransactionFeed(
    transactionFeedApplicationState: TransactionFeedApplicationState
) {
    val listState = transactionFeedApplicationState.lazyListState

    var isAtBottom by remember { mutableStateOf(false) }
    var scrollOffset by remember { mutableFloatStateOf(0.0f) }
    val scrollProgress = if(isAtBottom) 0f else scrollOffset
    val innerPadding = windowPadding
    val nestedScrollConnection = remember { object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            scrollOffset = (scrollOffset - available.y / 700).coerceIn(0f, 1f)
            return Offset.Zero
        }

        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset { return Offset.Zero }
    } }
    val today by updatingToday()
    val earliest by transactionFeedApplicationState.earliestTransaction.collectAsState()

    LaunchedEffect(Unit) {
        launch {
            snapshotFlow { listState.firstVisibleItemIndex }
                .distinctUntilChanged()
                .collect { lastVisible ->
                    isAtBottom = if(lastVisible <= 0){
                        scrollOffset = 0f
                        true
                    } else {
                        false
                    }
                }
        }
    }
    Box(
        Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .background(Theme.background)
                .edgeToEdgeGradient(Theme.background, innerPadding)
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection)
            ,
            state = listState,
            reverseLayout = true,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(Modifier.height(innerPadding.calculateBottomPadding()))
            }
            items((today - earliest + 1).toInt(), { it }) { day ->
                val date = today.minusDays(day.toLong())
                val transactionsRaw by transactionFeedApplicationState.getTransaction(date).collectAsState()
                val transactions = rememberLastValidNonNull(transactionsRaw)
                if(transactions == null) {
                    LifeProgressIndicator(Modifier.size(50.dp), Theme.primary)
                    return@items
                }
                if(transactions.isEmpty()) return@items
                Box(
                    Modifier
                        .setMaxTabletWidth()
                    ,
                    contentAlignment = Alignment.Center
                ) {
                    BankingDaySummary(transactions.sumOf { it.amount }, date)
                }
                transactions.forEachIndexed { i, transaction ->
                    Box(
                        Modifier
                            .setMaxTabletWidth()
                        ,
                        contentAlignment = Alignment.Center
                    ) {
                        BankingEntryComposable(
                            transaction,
                            i == transactions.size - 1,
                            i == 0,
                        )
                    }
                }
            }
            item {
                Spacer(Modifier.height(innerPadding.calculateTopPadding()))
            }
        }
        fun poly(x: Float) = (-2)*x*x + x + 1
        // Yes this is the polynomial -2x^2 + x + 1
        Box(
            Modifier
                .alpha(poly(1-scrollProgress))
                .padding(20.dp)
                .size(60.dp)
                .align(Alignment.BottomEnd)
            ,
            contentAlignment = Alignment.Center
        ) {
            val coroutineScope = rememberCoroutineScope()
            Box(
                Modifier
                    .size(50.dp*(poly(1-scrollProgress)))
                    .boxShadow(
                        alpha = .5f,
                        blur = 10.dp,
                        shape = RoundedCornerShape(20)
                    )
                    .background(Theme.primaryContainer, RoundedCornerShape(20))
                    .rippleClick{
                        coroutineScope.launch {
                            listState.animateScrollToItem(0)
                        }
                    }
                ,
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(R.drawable.scroll_to_bottom),
                    "Scroll to bottom",
                    Modifier.size(40.dp),
                    Theme.primary
                )
            }
        }
    }
}