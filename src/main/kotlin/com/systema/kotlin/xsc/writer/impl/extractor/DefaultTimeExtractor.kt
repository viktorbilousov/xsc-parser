package com.systema.kotlin.xsc.writer.impl.extractor

import org.vib.sml.transaction.IDefaultSmlTransaction
import org.vib.sml.transaction.ISmlTransaction
import com.systema.kotlin.xsc.writer.TransactionJoinerBuilder

class DefaultTimeExtractor : SingleFieldExtractor(TransactionJoinerBuilder.COLUMN_TIME){
    override fun extractField(transaction: ISmlTransaction<*>): String? {
        if(transaction !is IDefaultSmlTransaction<*>) return null
        return transaction.dateTime
    }

}