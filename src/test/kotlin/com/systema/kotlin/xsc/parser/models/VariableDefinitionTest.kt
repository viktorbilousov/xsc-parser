package com.systema.kotlin.xsc.parser.models

import com.systema.kotlin.xsc.model.sml.VariableDefinition
import org.junit.jupiter.api.Test
import org.vib.logs.model.DataSource
import org.vib.parser.sml.reader.SmlParser
import io.kotest.matchers.shouldBe
import org.vib.sml.SmlType

class VariableDefinitionTest {
    val example = " < V ECID { VfeiName=\"TIME_FORMAT\" } '4010' > * U2; 0: 12Byte YYMMDDHHmmss 1: 16Byte YYYYMMDDHHmmsscc"

    @Test
    fun shouldParseDefinition(){
        val sml = SmlParser.Companion.instance.parseNext(DataSource.Companion.of(example))!!
        val res = VariableDefinition.Companion.of(sml.asObject)
        sml.smlType shouldBe SmlType.V
        res.type shouldBe VariableDefinition.Type.ECID
        sml.asObject.valueAsString shouldBe "'4010'"
        res.vfeiName shouldBe "TIME_FORMAT"
        res.comment shouldBe "U2; 0: 12Byte YYMMDDHHmmss 1: 16Byte YYYYMMDDHHmmsscc"
    }
}