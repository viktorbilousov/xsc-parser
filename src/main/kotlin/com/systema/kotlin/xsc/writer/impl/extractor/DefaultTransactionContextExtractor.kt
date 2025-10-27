package com.systema.kotlin.xsc.writer.impl.extractor

import org.vib.sml.transaction.ISmlTransaction
import org.vib.toolbox.inline
import com.systema.kotlin.xsc.writer.TransactionJoinerBuilder

open class DefaultTransactionContextExtractor(private val keepHeader: Boolean = false, override var pretty: Boolean = false): SingleFieldExtractor(TransactionJoinerBuilder.COLUMN_MESSAGE), IContentExtractor {

    override fun extractField(transaction: ISmlTransaction<*>): String? {

        val text = if(keepHeader) return transaction.toString()
        else  transaction.content.toString();

        return if(!pretty){
            text.inline()
        } else{
            text;
        }

    }

}