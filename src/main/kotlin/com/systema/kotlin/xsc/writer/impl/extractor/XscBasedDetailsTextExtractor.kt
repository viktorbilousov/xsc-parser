package com.systema.kotlin.xsc.writer.impl.extractor

import org.vib.sml.transaction.ISmlTransaction
import org.vib.sml.transaction.SxFx
import org.vib.toolbox.ignoreException
import org.vib.toolbox.logger
import com.systema.kotlin.xsc.data.EqsXscData
import com.systema.kotlin.xsc.model.sml.CollectionEventDefinitionSml
import com.systema.kotlin.xsc.model.sml.RemoteCommandDefinitionSml
import com.systema.kotlin.xsc.parser.helpers.SmlUtils
import com.systema.kotlin.xsc.tools.XSCProperties
import com.systema.kotlin.xsc.tools.vfieName
import com.systema.kotlin.xsc.writer.TransactionJoinerBuilder
import org.vib.secs.datastructure.models.CollectionEventDefinition
import org.vib.secs.sxfx.S2F41RemoteCommandSml
import org.vib.secs.sxfx.S6F11EventReportSml
import org.vib.secs.tools.*

open class XscBasedDetailsTextExtractor(protected val xscData: EqsXscData): DefaultDetailsTextExtractor() {

    private val events = xscData.collectionEventDefinitions
    private val rcmd = xscData.remoteCommands
    private val extendedCommand = xscData.sections.filter { it.key.sxfx == SxFx(2,41,true) }.map { it.value }
    private val logger = logger(this)


    protected open fun extractFromEvent(
        ceid: Long,
        collectionEvent: S6F11EventReportSml,
        collectionEventDefinition: CollectionEventDefinitionSml?,
        transaction: ISmlTransaction<*> ): Map<String, String?>{

        val map = super.extractFromEvent(ceid, collectionEvent, transaction).toMutableMap()
        if(collectionEventDefinition == null) return map;

        map[TransactionJoinerBuilder.COLUMN_NAME] = collectionEventDefinition.vfieName ?: collectionEventDefinition.name


        val replaceItems = collectionEventDefinition.getProperty(XSCProperties.ReplaceItems) ?: mapOf()
        map.putAll(replaceItems.mapValues { formatAdditionalEventParameter(it.key, it.value.toString()) })


        val additionalInformtaion = ignoreException(handle = {e-> logger.error("Cannot extract attitional information from event ", e)})
                { extractAdditionalInformationFromEvent(ceid, collectionEvent, collectionEventDefinition, transaction) } ?: mapOf()
        map.putAll(additionalInformtaion.filter { it.value != null }
            .mapValues { formatAdditionalEventParameter(it.key, it.value!!) })

        return map
    }

    protected open fun formatAdditionalEventParameter(key: String, value: String): String {
        return key.lowercase() + "=" + value
    }


    protected open fun extractAdditionalInformationFromEvent( ceid: Long,
                                                         collectionEvent: S6F11EventReportSml,
                                                         collectionEventDefinition: CollectionEventDefinitionSml?,
                                                         transaction: ISmlTransaction<*> ): Map<String, String?>{
        return super.extractAdditionalInformationFromEvent(ceid, collectionEvent, transaction)
    }

    protected open fun extractForRemoteCommand(rcmd: S2F41RemoteCommandSml, remoteCommandDefinition: RemoteCommandDefinitionSml?, transaction: ISmlTransaction<*> ): Map<String, String?> {

        val name = remoteCommandDefinition
            ?.let { it.vfieName ?: it.rcmdName }
            ?: rcmd.vfieName ?: rcmd.rcmdName

        return mapOf(
            TransactionJoinerBuilder.COLUMN_NAME to name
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
                val definition = events.firstOrNull { it.ceid == event.ceid }
                extractFromEvent(event.ceid.id, event, definition, transaction )
            }
            S2F41W -> {
                val cmd = ignoreException { S2F41RemoteCommandSml.of(content.asSmlList) } ?: return mapOf()
                val definition = rcmd.firstOrNull { cmd.rcmdName == it.rcmdName }
                extractForRemoteCommand(cmd, definition, transaction)
            }
            else -> super.extract(transaction)
        }
    }
}
