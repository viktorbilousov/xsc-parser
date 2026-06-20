package com.systema.kotlin.xsc.parser.models

import org.junit.jupiter.api.Test
import org.vib.logs.model.DataSource
import org.vib.logs.reader.impl.SimpleStreamDeserializerReader
import org.vib.parser.sml.reader.SmlParser
import org.vib.parser.sml.stream.RegexTransactionDeserializer

class ParseEventTest {

    companion object{

        const val EVENT = """<L [3]
   <U4 187409 >
   <U4 390104 >
   <L [1]
      <L [2]
         <U4 10050 >
         <L [6]
            <A L4D230802T230551.12 >
            <A L2D230802T230454.12 >
            <A BO.E.BOM.BottomSubstrate >
            <U1 1 >
            <A L2D230802T230454.12 >
            <A L2D230802T230454.12_ >
         >
      >
   >
>."""

        const val TRANSAKTION = "S6F11 W :  Unknown\n$EVENT"


    }

    @Test
    fun shouldParseEvent(){
        println(SmlParser.Companion.instance.parseNext(DataSource.Companion.of(TRANSAKTION)))
    }

    @Test
    fun shouldParseTransaction(){
        val parser = RegexTransactionDeserializer {
            line("$SxFx :  $NAME")
        }
        SimpleStreamDeserializerReader(parser).parseNext(DataSource.Companion.of(TRANSAKTION))
    }
}