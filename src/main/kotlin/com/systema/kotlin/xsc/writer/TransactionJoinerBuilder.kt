package com.systema.kotlin.xsc.writer

import org.vib.sml.transaction.ISmlTransaction
import com.systema.kotlin.xsc.writer.impl.SmlTransactionsStringifier
import org.vib.logs.writer.AListStringifier.FieldExtractor
import org.vib.logs.writer.AListStringifier.NumberFormatter
import org.vib.logs.writer.IListStringifier

class TransactionJoinerBuilder : ATransactionJoinerBuilder<SmlTransactionsStringifier>() {
    companion object{

        const val COLUMN_TIME = ATransactionJoinerBuilder.COLUMN_TIME
        const val COLUMN_SXFX = ATransactionJoinerBuilder.COLUMN_SXFX
        const val COLUMN_LABEL = ATransactionJoinerBuilder.COLUMN_LABEL
        const val COLUMN_NAME = ATransactionJoinerBuilder.COLUMN_NAME
        const val COLUMN_MESSAGE = ATransactionJoinerBuilder.COLUMN_MESSAGE

        val defaultColumns = ATransactionJoinerBuilder.defaultColumns

        fun build(builder: TransactionJoinerBuilder.() -> Unit): IListStringifier<ISmlTransaction<*>> {
            return TransactionJoinerBuilder().apply(builder).build()
        }

        fun default() = build {
            applyDefaultColumns()
            applyDefaultExtractor()
        }
    }

    private var pretty: Boolean? = null

    fun pretty(pretty: Boolean){
        this.pretty = pretty;
    }

    override fun build(
        columns: List<String>,
        extractors: List<FieldExtractor<ISmlTransaction<*>>>,
        numberFormatter: NumberFormatter,
        startNumber: Int
    ): SmlTransactionsStringifier {
        return SmlTransactionsStringifier(columns, extractors, startNumber, true, numberFormatter).apply {
            if(pretty != null) {
                this.printContentPretty(pretty!!)
            }
        }
    }

}