package com.myxoz.life.lifeui.helper

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import com.myxoz.life.lifecore.ldc.Bank
import com.myxoz.life.lifecore.ldc.BankParser

@Composable
fun resolveBank(context: Context, bankParser: BankParser, iban: String?) =
    produceState<Bank?>(null, iban) {
        value = bankParser.resolveIban(context, iban ?: return@produceState)
    }