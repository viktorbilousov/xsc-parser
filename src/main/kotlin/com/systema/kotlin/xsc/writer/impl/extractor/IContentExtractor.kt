package com.systema.kotlin.xsc.writer.impl.extractor

import org.vib.sml.transaction.ISmlTransaction
import org.vib.logs.writer.AListStringifier.FieldExtractor

interface IContentExtractor : FieldExtractor<ISmlTransaction<*>>{
    var pretty : Boolean
}