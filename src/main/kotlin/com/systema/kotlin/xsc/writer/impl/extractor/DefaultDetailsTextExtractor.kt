package com.systema.kotlin.xsc.writer.impl.extractor

import org.vib.sml.transaction.ISmlTransaction
import org.vib.sml.transaction.SxFx
import org.vib.toolbox.ignoreException
import org.vib.toolbox.logger
import com.systema.kotlin.xsc.model.sml.CollectionEvent
import com.systema.kotlin.xsc.model.sml.RemoteCommand
import com.systema.kotlin.xsc.tools.S2F41W
import com.systema.kotlin.xsc.tools.S6F11W
import com.systema.kotlin.xsc.writer.TransactionJoinerBuilder
import org.vib.logs.writer.AListStringifier.FieldExtractor

open class DefaultDetailsTextExtractor(): FieldExtractor<ISmlTransaction<*>> {

    private val logger = logger(this)

    protected val ignoredCoumns: MutableSet<String> = mutableSetOf()


    protected open fun extractFromEvent(
        ceid: Long,
        collectionEvent: CollectionEvent,
        transaction: ISmlTransaction<*> ): Map<String, String?>{

      return mapOf()
    }


    protected open fun extractAdditionalInformationFromEvent( ceid: Long,
                                                         collectionEvent: CollectionEvent,
                                                         transaction: ISmlTransaction<*> ): Map<String, String?>{
        return mapOf()
    }

    protected open fun extractForRemoteCommand(remoteCommand: RemoteCommand, transaction: ISmlTransaction<*> ): Map<String, String?> {
        return mapOf(
            TransactionJoinerBuilder.COLUMN_NAME to remoteCommand.name
        );
    }


    override fun extract(transaction: ISmlTransaction<*>): Map<String, String?> {
        val content = transaction.content
        val S6F11 = SxFx(6,11)
        return when(transaction.sxfx){
            S6F11W, S6F11 -> {
                val event : CollectionEvent
                try {
                    event = CollectionEvent.of(content.asSmlList);
                }catch (e: Exception){
                    logger.warn("Cannot Parse Collection Event", e)
                    return mapOf()
                }
                extractFromEvent(event.ceid.id, event, transaction )
            }
            S2F41W -> {
                val cmd = ignoreException { RemoteCommand.of(content.asSmlList) } ?: return mapOf()

                extractForRemoteCommand( cmd, transaction)
            }
            else -> mapOf()
        }
    }
}
