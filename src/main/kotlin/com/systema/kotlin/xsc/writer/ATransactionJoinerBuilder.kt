package com.systema.kotlin.xsc.writer

import org.vib.sml.transaction.ISmlTransaction
import org.vib.toolbox.builders.Builder
import com.systema.kotlin.xsc.writer.impl.SmlTransactionsStringifier
import com.systema.kotlin.xsc.writer.impl.extractor.DefaultDetailsTextExtractor
import com.systema.kotlin.xsc.writer.impl.extractor.DefaultSxFxExtractor
import com.systema.kotlin.xsc.writer.impl.extractor.DefaultTimeExtractor
import com.systema.kotlin.xsc.writer.impl.extractor.DefaultTransactionLabelExtractor
import com.systema.kotlin.xsc.writer.impl.extractor.DefaultTransactionContextExtractor
import com.systema.kotlin.xsc.writer.impl.extractor.IContentExtractor
import org.vib.logs.writer.AListStringifier.Companion.RECORD_NUMBER
import org.vib.logs.writer.AListStringifier.Companion.UNDEFINED
import org.vib.logs.writer.AListStringifier.FieldExtractor
import org.vib.logs.writer.AListStringifier.NumberFormatter
import org.vib.logs.writer.IListStringifier

abstract class ATransactionJoinerBuilder<S: IListStringifier<ISmlTransaction<*>>> : Builder<S>{
    companion object{
        const val COLUMN_TIME = "time";
        const val COLUMN_SXFX = "sxfx";
        const val COLUMN_LABEL = "label";
        const val COLUMN_NAME = "name";
        const val COLUMN_MESSAGE = "message";

        val defaultColumns = listOf(
            RECORD_NUMBER,
            COLUMN_TIME,
            COLUMN_SXFX,
            COLUMN_LABEL,
            COLUMN_NAME,
            UNDEFINED,
            COLUMN_MESSAGE
        )

        private val defaultNumberFormatter : NumberFormatter = NumberFormatter{
            "[$it]"
        }

    }

    protected var defaultColumsAreUsed = false;
    val columns = mutableListOf<String>()
    val extractor = mutableListOf<FieldExtractor<ISmlTransaction<*>>>()

    fun columns(cols: List<String>){
        if(defaultColumsAreUsed){
            val undefinedIndex = columns.indexOf(UNDEFINED)
            if(undefinedIndex == -1){
                columns.addAll(cols)
            }
            else{
                for ((index, colName) in cols.withIndex()) {
                    columns.add(undefinedIndex + index , colName);
                }
            }
        }
        else{
            columns.addAll(cols)
        }
    }
    fun applyDefaultColumns(){
        if(defaultColumsAreUsed) return
        if(columns.isEmpty()){
            columns.addAll(defaultColumns);
            defaultColumsAreUsed = true;
        }
        else {
            val cols = columns.toList()
            columns.clear()
            columns.addAll(defaultColumns);
            columns(cols)
        }
    }

    fun addExtractor(extractor: FieldExtractor<out ISmlTransaction<*>>){
        this.extractor.add ( extractor as FieldExtractor<ISmlTransaction<*>> )
    }

    fun applyDefaultExtractor(){
        addExtractor(DefaultTimeExtractor())
        addExtractor(DefaultTransactionLabelExtractor())
        addExtractor(DefaultTransactionContextExtractor())
        addExtractor(DefaultDetailsTextExtractor())
        addExtractor(DefaultSxFxExtractor())
    }

    var startNumber = 1;
    protected var numberFormatter : NumberFormatter = defaultNumberFormatter
    private set;

    fun numberFormatter(numberFormatter: NumberFormatter){
        this.numberFormatter = numberFormatter;
    }

    final override fun build() : S {
        return build(columns, extractor, numberFormatter, startNumber)
    }


    protected abstract fun build(columns: List<String>, extractors: List<FieldExtractor<ISmlTransaction<*>>>, numberFormatter: NumberFormatter, startNumber: Int) : S
}