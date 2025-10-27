package com.systema.kotlin.xsc.writer.impl.filters


import org.vib.sml.transaction.IDefaultSmlTransaction
import org.vib.sml.transaction.ISmlTransaction
import org.vib.sml.transaction.SxFx

class TransactionsFilter(val allowedTransactions: Collection<SxFx>, val onlyRequests: Boolean = false, val onlyReplies: Boolean = false): IFilter<ISmlTransaction<*>> {
    override fun filter(obj: ISmlTransaction<*>): Boolean {
        if(!allowedTransactions.isEmpty() && !allowedTransactions.contains(obj.sxfx)) return false
        if(onlyReplies && obj.sxfx.function % 2 == 1 ) return false
        if(onlyRequests && obj.sxfx.function % 2 == 0 ) return false
        return true
    }
}

fun RecordFiltersCollection.transactions(allowedTransactions: Collection<SxFx>): IFilter<ISmlTransaction<*>> {
    return TransactionsFilter(allowedTransactions)
}


fun RecordFiltersCollection.transactions(onlyRequests: Boolean = false, onlyReplies: Boolean = false) : IFilter<ISmlTransaction<*>>{
    return TransactionsFilter(listOf(), onlyRequests, onlyReplies)
}