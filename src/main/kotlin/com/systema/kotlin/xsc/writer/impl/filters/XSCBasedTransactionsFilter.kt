package com.systema.kotlin.xsc.writer.impl.filters

import org.vib.sml.transaction.ISmlTransaction
import com.systema.kotlin.xsc.data.EqsXscData

open class XSCBasedTransactionsFilter(eqsXscData: EqsXscData) : EventsFilter(eqsXscData.collectionEventDefinitions.toList().map { it.ceid })

fun RecordFiltersCollection.xsc(xscData: EqsXscData): IFilter<ISmlTransaction<*>> = XSCBasedTransactionsFilter(xscData)