package com.myxoz.life.storage.api.syncables

import com.myxoz.life.storage.api.syncables.additionals.TransactionSplitPart

@ConsistentCopyVisibility
data class TransactionSplitSyncable internal constructor(
    override val id: Long,
    val syncableId: Long?,
    val remoteId: String?,
    val parts: List<TransactionSplitPart>
): Syncable {
    val key = syncableId to remoteId
}