package com.myxoz.life.transactions.mycard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifecore.ldc.LargeDataCache
import com.myxoz.life.lifeui.modifiers.SCREENMAXWIDTH
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.windowPadding
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.presentation.BankingFormating.formatCents
import com.myxoz.life.transactions.helper.resolveBank
import com.myxoz.life.transactions.overview.BankCard

@Composable
fun MyCard(largeDataCache: LargeDataCache, myCardApplicationState: MyCardApplicationState) {
    val showBalance by myCardApplicationState.showBalance.collectAsState()
    val self by myCardApplicationState.self.collectAsState(null)
    val balance by myCardApplicationState.balance.collectAsState(null)
    val context = LocalContext.current

    val innerPadding = windowPadding
    Box(
        Modifier
            .widthIn(max = SCREENMAXWIDTH)
            .fillMaxWidth(.9f)
        ,
        Alignment.Center
    ) {
        Box(
            Modifier
                .padding(vertical = 50.dp + innerPadding.calculateTopPadding() + 10.dp)
                .background(Theme.surfaceContainer, CircleShape)
                .clip(CircleShape)
                .rippleClick(run = myCardApplicationState::toggleBalance)
                .fillMaxWidth()
                .padding(vertical = 20.dp)
                .align(Alignment.TopCenter)
        ) {
            Text(
                if (showBalance)
                    balance?.toInt()?.formatCents(true) ?: "Unbekannt"
                else
                    if(balance != null) "· · · , · · €" else "? ? ? , ? ? €",
                Modifier
                    .fillMaxWidth(),
                color = Theme.primary,
                fontFamily = FontFamily.Display.family,
                fontSize = FontSize.XXLARGE.size,
                textAlign = TextAlign.Center
            )
        }
        val selfIban = self?.iban
        val bank by resolveBank(context, largeDataCache, selfIban)

        BankCard(
            self?.fullName ?: "Ich",
            self?.iban ?: "***",
            bank,
            self
        )
        Spacer(Modifier.height(innerPadding.calculateBottomPadding()))
    }
}

