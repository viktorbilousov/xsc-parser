package com.systema.kotlin.xsc.writer.impl.extractor

import org.vib.sml.transaction.ISmlTransaction
import com.systema.kotlin.xsc.writer.TransactionJoinerBuilder

class DefaultSxFxExtractor : SingleFieldExtractor(TransactionJoinerBuilder.COLUMN_SXFX){
    override fun extractField(transaction: ISmlTransaction<*>): String? {
        return transaction.sxfx.toString()
    }

}