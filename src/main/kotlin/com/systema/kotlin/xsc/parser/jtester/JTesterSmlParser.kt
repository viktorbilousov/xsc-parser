package com.systema.kotlin.xsc.parser.jtester

import com.systema.kotlin.xsc.jtester.JTesterScenarioSml
import org.vib.sml.IMutableSmlObject
import org.vib.sml.SmlType
import org.vib.sml.stream.SmlStreamDeserializer
import org.vib.toolbox.reader.HistoryReader
import org.vib.toolbox.reader.MatchPosition


class JTesterSmlParser : SmlStreamDeserializer() {

    override val alph: List<Char> = super.alph.toMutableList().apply { this.add('$') }

    companion object{
        val instance = JTesterSmlParser()
    }

    override fun parseObject(reader: HistoryReader): IMutableSmlObject {
        val position = reader.markPosition()
        val ( smlType, _) = readTypeAndNumber(reader)
        if(smlType == SmlType.A){
            val line = reader.readTo('>', '\n', matchPosition = MatchPosition.BEFORE)!!
            reader.goForward()
            if(reader.peekCurrent() == '>'){
                if(line.count{it == '\''} >= 8){  // SLOW!!
                    return JTesterScenarioSml(line)
                }
            }
        }

        reader.resetPosition(position)

        return super.parseObject(reader)
    }

}