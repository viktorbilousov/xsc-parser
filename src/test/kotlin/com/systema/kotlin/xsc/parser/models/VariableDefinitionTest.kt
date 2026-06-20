package com.systema.kotlin.xsc.parser.models

import com.systema.kotlin.xsc.model.sml.VariableDefinition
import org.junit.jupiter.api.Test
import org.vib.logs.model.DataSource
import org.vib.parser.sml.reader.SmlParser

class VariableDefinitionTest {
    val example = " < V ECID { VfeiName=\"TIME_FORMAT\" } '4010' > * U2; 0: 12Byte YYMMDDHHmmss 1: 16Byte YYYYMMDDHHmmsscc"

    @Test
    fun shouldParseDefinition(){
        val sml = SmlParser.Companion.instance.parseNext(DataSource.Companion.of(example))!!
        val res = VariableDefinition.Companion.of(sml.asObject)
        println(res)
    }
}