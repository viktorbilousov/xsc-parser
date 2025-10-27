package com.systema.kotlin.xsc.parser

import com.systema.kotlin.xsc.data.XscData
import com.systema.kotlin.xsc.data.XscTransaction
import org.vib.logs.model.DataSource
import org.vib.logs.reader.FStreamReader
import org.vib.logs.reader.StreamReader
import org.vib.logs.utils.StreamReaderCoroutinesUtils
import org.vib.sml.stream.ISmlDeserializer
import org.vib.sml.transaction.ISmlTransaction
import org.vib.toolbox.IParser
import java.io.File
import java.io.InputStream
import java.io.Reader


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
        val text = reader.readLines().filter { it.trimStart().startsWith("//") }.joinToString("\n")
        return parse(text)
    }


    override fun parse(string: String): XscData {
        return readString(string)
    }

    fun read(input: InputStream) = readString(input.bufferedReader().readText())
    fun read(input: Reader): XscData {
        val transactions = StreamReaderCoroutinesUtils.readAll(StreamReaderCoroutinesUtils.Input(fileReader, DataSource.of(input)))
        return XscData.from(transactions.associate { it.header to it.content })
    }
    fun read(file: File) = readString(file.readText())

    fun readString(xsc: String) : XscData {
        val text = xsc.lines().filterNot { it.trimStart().startsWith("//") }.joinToString("\n")
        val transactions = StreamReaderCoroutinesUtils.readAll(StreamReaderCoroutinesUtils.Input(fileReader, DataSource.of(text)))
       return XscData.from(transactions.associate { it.header to it.content })
    }

}