package com.systema.kotlin.xsc.writer.impl.extractor

import com.systema.kotlin.xsc.writer.TransactionJoinerBuilder
import org.vib.logs.writer.AListStringifier.FieldExtractor
import org.vib.secs.sxfx.S2F41RemoteCommandSml
import org.vib.secs.sxfx.S6F11EventReportSml
import org.vib.secs.tools.S2F41W
import org.vib.secs.tools.S6F11W
import org.vib.sml.transaction.ISmlTransaction
import org.vib.sml.transaction.SxFx
import org.vib.toolbox.ignoreException
import org.vib.toolbox.logger

open class DefaultDetailsTextExtractor(): FieldExtractor<ISmlTransaction<*>> {

    private val logger = logger(this)

    protected val ignoredColumns: MutableSet<String> = mutableSetOf()


    protected open fun extractFromEvent(
        ceid: Long,
        collectionEvent: S6F11EventReportSml,
        transaction: ISmlTransaction<*> ): Map<String, String?>{

      return mapOf()
    }


    protected open fun extractAdditionalInformationFromEvent( ceid: Long,
                                                         collectionEvent: S6F11EventReportSml,
                                                         transaction: ISmlTransaction<*> ): Map<String, String?>{
        return mapOf()
    }

    protected open fun extractForRemoteCommand(remoteCommand: S2F41RemoteCommandSml, transaction: ISmlTransaction<*> ): Map<String, String?> {
        return mapOf(
            TransactionJoinerBuilder.COLUMN_NAME to remoteCommand.name
        );
    }


    override fun extract(transaction: ISmlTransaction<*>): Map<String, String?> {
        val content = transaction.content
        val S6F11 = SxFx(6,11)
        return when(transaction.sxfx){
            S6F11W, S6F11 -> {
                val event : S6F11EventReportSml
                try {
                    event = S6F11EventReportSml.of(content.asSmlList);
                }catch (e: Exception){
                    logger.warn("Cannot Parse Collection Event", e)
                    return mapOf()
                }
                extractFromEvent(event.ceid.id, event, transaction )
            }
            S2F41W -> {
                val cmd = ignoreException { S2F41RemoteCommandSml.of(content.asSmlList) } ?: return mapOf()

                extractForRemoteCommand( cmd, transaction)
            }
            else -> mapOf()
        }
    }
}
