package com.systema.kotlin.xsc.writer.impl.filters


import org.vib.sml.transaction.ISmlTransaction
import org.vib.toolbox.ignoreException
import org.vib.secs.datastructure.sml.id.Ceid
import org.vib.secs.sxfx.S6F11EventReportSml
import org.vib.secs.tools.S6F11W
import java.util.logging.Logger

open class EventsFilter(private val allowedCeids: List<Ceid>? = null,
                        private val eventsOnly: Boolean = false,
                        private val filter: (S6F11EventReportSml) -> Boolean = {true}) : IFilter<ISmlTransaction<*>> {

    protected val logger : Logger = Logger.getLogger(this::class.java.simpleName)

    override fun filter(transaction: ISmlTransaction<*>): Boolean {
        if(transaction.sxfx != S6F11W) return !eventsOnly
        val collectionEvent = ignoreException {  S6F11EventReportSml.of(transaction.content.asSmlList) }
        if(collectionEvent == null){
            logger.warning("Cannot parse transaction to event $transaction")
            return false
        }

        if(allowedCeids != null && !allowedCeids.contains(collectionEvent.ceid)) return false

        return this.filter(collectionEvent);
    }
}

fun <T: ISmlTransaction<*>> RecordFiltersCollection.smlEvents(allowedCeids: List<Ceid>? = null,
                                      eventsOnly: Boolean = false,
                                      filter: (S6F11EventReportSml) -> Boolean = {true})
        : IFilter<T> = EventsFilter(allowedCeids, eventsOnly, filter) as IFilter<T>
