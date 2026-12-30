package com.systema.kotlin.xsc.parser.models

import org.junit.jupiter.api.Test
import org.vib.logs.model.DataSource
import org.vib.logs.reader.impl.SimpleStreamDeserializerReader
import org.vib.parser.sml.reader.SmlParser
import org.vib.parser.sml.stream.RegexTransactionDeserializer
import io.kotest.matchers.shouldBe
import org.vib.sml.SmlType
import org.vib.sml.transaction.SxFx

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
        val event = SmlParser.instance.parseNext(DataSource.of(EVENT))!!.asSmlList
        event.size shouldBe 3
        event[0].smlType shouldBe SmlType.U4
        event.getAsObject(0).valueAsLong shouldBe 187409L
        event.getAsObject(1).valueAsLong shouldBe 390104L
        val report = event.getAsList(2).getAsList(0)
        report.size shouldBe 2
        report.getAsObject(0).valueAsLong shouldBe 10050L
        val values = report.getAsList(1)
        values.size shouldBe 6
        values.map { it.smlType } shouldBe listOf(SmlType.A, SmlType.A, SmlType.A, SmlType.U1, SmlType.A, SmlType.A)
        values.getAsObject(0).name shouldBe "L4D230802T230551.12"
        values.getAsObject(0).value shouldBe null
        values.getAsObject(3).valueAsInt shouldBe 1
        values.getAsObject(5).name shouldBe "L2D230802T230454.12_"
        values.getAsObject(5).value shouldBe null
    }

    @Test
    fun shouldParseTransaction(){
        val parser = RegexTransactionDeserializer {
            line("$SxFx :  $NAME")
        }
        val transaction = SimpleStreamDeserializerReader(parser).parseNext(DataSource.of(TRANSAKTION))!!
        transaction.sxfx shouldBe SxFx(6, 11, true)
        transaction.content.asSmlList.size shouldBe 3
    }
}