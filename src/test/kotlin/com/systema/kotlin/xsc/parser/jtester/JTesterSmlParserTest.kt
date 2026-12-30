package com.systema.kotlin.xsc.parser.jtester

import com.systema.kotlin.xsc.parser.XSCReader
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.vib.sml.SmlType
import org.vib.sml.transaction.SxFx
import org.vib.parser.sml.stream.SmlStreamDeserializer

class JTesterSmlParserTest {
    @Test
    fun `real jtester fixture retains scenario names and actions`() {
        val text = checkNotNull(javaClass.getResourceAsStream("/jtester/jtester-850lt.xsc"))
            .bufferedReader().use { it.readText() }
        val parser = object : SmlStreamDeserializer() {
            override val alph = super.alph + '$'
        }
        val scenarios = XSCReader(parser).parse(text).getOrThrow("SCENARIOS").asSmlList
        scenarios.size shouldBe 90
        scenarios.take(3).map { it.name } shouldBe listOf("ALIGNER1_STATE_CHANGE", "CALIBRATION_DONE", "CARRIER1_ARRIVED")
        val first = scenarios.getAsList(0)
        first.size shouldBe 1
        first.getAsObject(0).valueAsString shouldBe "S6F11_ERS_ALIGNER1_STATUS | S6F12_ERA_ALIGNER1_STATUS' '' '' '' '"
        val second = scenarios.getAsList(1)
        second.size shouldBe 2
        second.getAsObject(0).valueAsString shouldBe "#' 'wait' '1000' '' '"
        second.getAsObject(1).valueAsString shouldBe "S6F11_ERS_CALIBRATION_DATA | S6F12_ERA_CALIBRATION_DATA' '' '' '' '"
        val third = scenarios.getAsList(2)
        third.size shouldBe 1
        third.getAsObject(0).valueAsString shouldBe "S6F11_ERS_CARRIER1_ARRIVED | S6F12_ERA_CARRIER1_ARRIVED' 'set' '${'$'}CARRIER1_STATUS=1' '' '"
    }

    @Test
    fun `scenario names and actions retain order and values`() {
        val text = """
            SCENARIOS: S30F1
            <L
              <L FIRST
                <A '#' 'wait' '1000' '' ''>
                <A 'S6F11_EVENT | S6F12_REPLY' '' '' '' ''>
              >
              <L SECOND
                <A '#' 'set' '${'$'}VALUE=1' '' ''>
              >
            >
            .
        """.trimIndent()
        val data = XSCReader().parse(text)
        data.sections.size shouldBe 1
        data.sections.keys.single().sxfx shouldBe SxFx(30, 1)
        val scenarios = data.getOrThrow("SCENARIOS").asSmlList
        scenarios.size shouldBe 2
        scenarios.map { it.name } shouldBe listOf("FIRST", "SECOND")
        val first = scenarios.getAsList(0)
        first.size shouldBe 2
        first.map { it.smlType } shouldBe listOf(SmlType.A, SmlType.A)
        first.getAsObject(0).valueAsString shouldBe "#' 'wait' '1000' '' '"
        first.getAsObject(1).valueAsString shouldBe "S6F11_EVENT | S6F12_REPLY' '' '' '' '"
        val second = scenarios.getAsList(1)
        second.size shouldBe 1
        second.getAsObject(0).valueAsString shouldBe "#' 'set' '${'$'}VALUE=1' '' '"
    }
}
