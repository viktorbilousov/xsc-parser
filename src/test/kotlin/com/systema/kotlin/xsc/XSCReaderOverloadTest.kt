package com.systema.kotlin.xsc

import com.systema.kotlin.xsc.parser.XSCReader
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.vib.parser.sml.exception.SmlParserException
import org.vib.sml.SmlType
import org.vib.sml.transaction.SxFx
import org.vib.toolbox.IParser
import java.io.ByteArrayInputStream
import java.io.StringReader

class XSCReaderOverloadTest {
    private val lines = listOf(
        "// comment", "EXAMPLE: S2F41 W * command", "<L", "<A 'hello'>", "<U4 42>", ">", ".",
        "EMPTY:", "<L>", "."
    )

    @Test
    fun `all input overloads parse the same sections without closing caller input`() {
        val parser: IParser<com.systema.kotlin.xsc.data.XscData> = XSCReader()
        for (ending in listOf("\n", "\r\n", "mixed")) {
            for (finalNewline in listOf(false, true)) {
                val text = lines.mapIndexed { i, line ->
                    line + if (i == lines.lastIndex && !finalNewline) "" else
                        if (ending == "mixed") if (i % 2 == 0) "\r\n" else "\n" else ending
                }.joinToString("")
                val reader = object : StringReader(text) {
                    var closed = false
                    override fun close() { closed = true; super.close() }
                }
                val stream = object : ByteArrayInputStream(text.toByteArray(Charsets.UTF_8)) {
                    var closed = false
                    override fun close() { closed = true; super.close() }
                }
                val results = listOf(parser.parse(text), parser.parse(reader), parser.parse(stream))
                reader.closed shouldBe false
                stream.closed shouldBe false
                results.forEach { data ->
                    data.sections.size shouldBe 2
                    val section = data.sections.keys.first { it.name == "EXAMPLE" }
                    section.sxfx shouldBe SxFx(2, 41, true)
                    section.comment shouldBe "command"
                    val list = data.getOrThrow("EXAMPLE").asSmlList
                    list.size shouldBe 2
                    list[0].smlType shouldBe SmlType.A
                    list.getAsObject(0).valueAsString shouldBe "hello"
                    list[1].smlType shouldBe SmlType.U4
                    list.getAsObject(1).valueAsLong shouldBe 42L
                    data.getOrThrow("EMPTY").asSmlList.size shouldBe 0
                }
            }
        }
    }

    @Test
    fun `empty jtester fixture has exact sections`() {
        val text = checkNotNull(javaClass.getResourceAsStream("/jtester/emptyJtester.xsc"))
            .bufferedReader().use { it.readText() }
        val data = XSCReader().parse(text)
        data.sections.keys.map { it.name } shouldBe listOf("SET_GLOBALS", "SET_GLOBALS_ACK", "GLOBALS", "SCENARIOS", "EVENTS")
        listOf("SET_GLOBALS", "GLOBALS", "SCENARIOS", "EVENTS").forEach {
            data.getOrThrow(it).asSmlList.size shouldBe 0
        }
        data.getOrThrow("SET_GLOBALS_ACK").smlType shouldBe SmlType.B
        data.getOrThrow("SET_GLOBALS_ACK").asObject.valueAsInt shouldBe 0
    }

    @Test
    fun `caller inputs remain open when parsing fails`() {
        val text = "BROKEN: S5F3 W\n<L\n<B ALED 0x80>\n>\n."
        val reader = object : StringReader(text) {
            var closed = false
            override fun close() { closed = true; super.close() }
        }
        val stream = object : ByteArrayInputStream(text.toByteArray(Charsets.UTF_8)) {
            var closed = false
            override fun close() { closed = true; super.close() }
        }
        assertThrows<SmlParserException> { XSCReader().parse(reader) }
        assertThrows<SmlParserException> { XSCReader().parse(stream) }
        reader.closed shouldBe false
        stream.closed shouldBe false
    }
}
