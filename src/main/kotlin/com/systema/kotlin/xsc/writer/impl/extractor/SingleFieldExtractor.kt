package com.systema.kotlin.xsc.writer.impl.extractor

import org.vib.sml.transaction.ISmlTransaction
import org.vib.logs.writer.AListStringifier.FieldExtractor

abstract class SingleFieldExtractor(val fieldName: String): FieldExtractor<ISmlTransaction<*>>{


    override fun extract(obj: ISmlTransaction<*>): Map<String, Any?> {
        val field = extractField(obj);
        return mapOf(fieldName to field)
    }

    abstract fun extractField(transaction: ISmlTransaction<*>): String?
}