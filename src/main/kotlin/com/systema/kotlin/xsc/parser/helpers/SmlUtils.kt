package com.systema.kotlin.xsc.parser.helpers

import org.vib.sml.SmlType
import org.vib.toolbox.TSUtil
import org.vib.toolbox.asText
import org.vib.toolbox.logger
import org.vib.toolbox.reader.goToNext
import org.vib.toolbox.reader.readToNext
import org.vib.sml.transaction.IDefaultSmlTransaction
import org.vib.toolbox.reader.HistoryReader
import org.vib.toolbox.reader.MatchPosition
import java.time.format.DateTimeFormatter

object SmlUtils {

    private val logger = logger<SmlUtils>()
    fun parseReplaceItems(replaceItemsStr: String): Map<String, Any>{
        // ReplaceItems=>>"PM/A=\"1\""<<
        //ReplaceItems="EVENT_ID/A=\"CONTROL_STATE_CHANGED\" CONTROL_STATE/A=\"REMOTE\""
        val reader : HistoryReader  = HistoryReader.ofBuffered(replaceItemsStr.reader());

        val map = mutableMapOf<String, Any>()

        while (reader.hasNext()) {
            val name2Type = reader.readTo('=', matchPosition = MatchPosition.BEFORE)!!.split("/")
            reader.goForward()
            val name = name2Type[0]
            val typeStr = name2Type[1]
            val type = SmlType.parse(typeStr)
            if(type != SmlType.A){
                logger.warn("Type $type of item $name is not supported!")
                if(!reader.goForwardTo('=')) break
                reader.goBackTo(' ')
            }

            reader.goForwardTo("\\\"");

            val valueStr = reader.readTo("\\\"", matchPosition = MatchPosition.BEFORE)!!
            map[name] = valueStr

            if(!reader.goForwardTo('=')) break
            reader.goBackTo(' ',  matchPosition = MatchPosition.BEFORE)
        }

        return map;
    }

    fun setTime(formatter: DateTimeFormatter) : (IDefaultSmlTransaction<*>) -> Unit = {
        if(it.time == null){
            it.time = TSUtil.parseTs(it.dateTime, formatter)
        }
    }


}