// Deactivated: this legacy deserializer has not been ported to the sml 2.x API.
//package com.systema.kotlin.xsc.parser.jtester
//
//import com.systema.kotlin.xsc.jtester.JTesterScenarioSml
//import org.vib.parser.sml.stream.SmlStreamDeserializer
//import org.vib.sml.ISmlObject
//import org.vib.sml.SmlType
//import org.vib.toolbox.reader.HistoryReader
//import org.vib.toolbox.reader.MatchPosition
//
//
//class JTesterSmlParser : SmlStreamDeserializer() {
//
//    override val alph: List<Char> = super.alph.toMutableList().apply { this.add('$') }
//
//    companion object{
//        val instance = JTesterSmlParser()
//    }
//
//    override fun parseObject(reader: HistoryReader): ISmlObject {
//        val position = reader.markPosition()
//        val ( smlType, _) = readTypeAndNumber(reader)
//        if(smlType == SmlType.A){
//            val line = reader.readTo('>', '\n', matchPosition = MatchPosition.BEFORE)!!
//            reader.goForward()
//            if(reader.peekCurrent() == '>'){
//                if(line.count{it == '\''} >= 8){  // SLOW!!
//                    return JTesterScenarioSml(line)
//                }
//            }
//        }
//
//        reader.resetPosition(position)
//
//        return super.parseObject(reader)
//    }
//
//}