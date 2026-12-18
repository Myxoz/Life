package com.myxoz.life.transactions.helper

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import com.myxoz.life.lifecore.ldc.Bank
import com.myxoz.life.lifecore.ldc.LargeDataCache

@Composable
internal fun resolveBank(context: Context, ldc: LargeDataCache, iban: String?) =
    produceState<Bank?>(null, iban) {
        value = ldc.resolveIban(context, iban ?: return@produceState)
    }