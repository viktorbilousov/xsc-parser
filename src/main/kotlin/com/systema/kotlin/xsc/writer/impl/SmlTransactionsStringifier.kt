package com.systema.kotlin.xsc.writer.impl

import org.vib.sml.transaction.ISmlTransaction
import com.systema.kotlin.xsc.writer.impl.extractor.DefaultTransactionContextExtractor
import com.systema.kotlin.xsc.writer.impl.extractor.IContentExtractor
import org.vib.logs.writer.ListToTableJoiner

open class SmlTransactionsStringifier : ListToTableJoiner<ISmlTransaction<*>> {


   init {
       this.valueExtractors.add(DefaultTransactionContextExtractor())
   }

    fun printContentPretty(pretty: Boolean){
        for (extractor in valueExtractors.filterIsInstance<IContentExtractor>()) {
            extractor.pretty = pretty
        }
    }


    constructor(
        colums: List<String>,
        valueExtractors: List<FieldExtractor<ISmlTransaction<*>>>,
        startNumber: Int,
        printLegend: Boolean,
        numberFormatter: NumberFormatter
    ) : super(colums, valueExtractors,  startNumber, printLegend, numberFormatter)


}