package com.myxoz.life.lifecore.ldc

import android.content.Context

class BankParser(private val bankMap: LargeDataCache.LDCStore<String, Bank>) {
    suspend fun resolveIban(context: Context, iban: String) = bankMap.get(context, iban.substring(4, 4+8))
}