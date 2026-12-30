package com.systema.kotlin.xsc.parser

import com.systema.kotlin.xsc.data.XscData
import com.systema.kotlin.xsc.data.XscTransaction
import org.vib.logs.pipeline.context.PipelineExecutionContext
import org.vib.logs.reader.StreamReader
import org.vib.parser.sml.exception.SmlParserException
import org.vib.parser.sml.stream.ISmlDeserializer
import org.vib.sml.ISmlElement
import org.vib.toolbox.IParser
import org.vib.toolbox.reader.HistoryReader
import org.vib.toolbox.reader.readToLineBreak
import java.io.File
import java.io.InputStream
import java.io.Reader
import java.io.StringReader


class XSCReader(smlParser: ISmlDeserializer = ISmlDeserializer.default) : IParser<XscData> {

    companion object{
        fun read(file: File): XscData {
            return XSCReader().read(file)
        }
    }

    val transactionParser = XscTransactionParser(smlParser)

    val fileReader = StreamReader(XscTransaction::class.java) {
        strict = true
        useParser(transactionParser) {
            whenLines {
                currentLine {
                    XscTransactionParser.Companion.isHeaderStarted(it)
                }
            }
        }
    }

    override fun parse(inputStream: InputStream): XscData {
        return parse(inputStream.bufferedReader())
    }

    override fun parse(reader: Reader): XscData {
        return readString(reader.readText())
    }


    override fun parse(string: String): XscData {
        return readString(string)
    }

    fun read(input: InputStream) = parse(input)
    fun read(input: Reader) = parse(input)
    fun read(file: File) = readString(file.readText())

    fun readString(xsc: String) : XscData {
        val text = xsc.lines().filterNot { it.trimStart().startsWith("//") }.joinToString("\n")
        val reader = HistoryReader.ofBuffered(StringReader(text))
        val context = PipelineExecutionContext.create()
        val sections = linkedMapOf<String, ISmlElement>()
        while (reader.hasNext()) {
            val position = reader.markPosition()
            val line = reader.readToLineBreak() ?: break
            if (XscTransactionParser.isHeaderStarted(line)) {
                reader.resetPosition(position)
                val transaction = try {
                    checkNotNull(transactionParser.deserializeNext(reader, context))
                } catch (e: Exception) {
                    throw SmlParserException("Cannot parse XSC section: $line", e)
                }
                sections[transaction.header] = transaction.content
            }
        }
        return XscData.from(sections)
    }

}