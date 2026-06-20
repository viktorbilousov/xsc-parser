package com.systema.kotlin.xsc.parser.models

import com.systema.kotlin.xsc.model.sml.CollectionEventDefinition
import com.systema.kotlin.xsc.tools.XSCProperties
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.vib.logs.model.DataSource
import org.vib.parser.sml.reader.SmlParser

class ParseCollectionEventTest {

    val event =  """<V CEID{VfeiName="COM_ENABLE" EventLevel8="COM_ENABLE"}  '-3'> * description""";

    @Test
    fun `should parse CollectionEventDefinition`() {
        val obj = SmlParser.Companion.instance.parseNext(DataSource.Companion.of(event))!!.asObject
        println(obj)
        val ceid = CollectionEventDefinition(obj)

        ceid.ceid.id shouldBe -3
        ceid.vfeiName shouldBe "COM_ENABLE"
        ceid.getProperty(XSCProperties.EventLevel8) shouldBe "COM_ENABLE"
        ceid.comment shouldBe "description"

    }



}