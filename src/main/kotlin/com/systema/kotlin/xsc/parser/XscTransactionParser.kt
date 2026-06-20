package com.systema.kotlin.xsc.parser

import org.vib.sml.ISmlElement
import org.vib.sml.transaction.SxFx
import com.systema.kotlin.xsc.data.XscTransaction
import org.vib.parser.sml.stream.ATransactionStreamDeserializer
import org.vib.parser.sml.stream.ISmlDeserializer


class XscTransactionParser(parser: ISmlDeserializer = ISmlDeserializer.default) : ATransactionStreamDeserializer<XscTransaction<ISmlElement>>(parser) {

    init {
        this.expectedHeaderLinesCnt = 1
    }

    override fun isHeaderEnd(line: String): Boolean {
        return true // inline
    }

    companion object{
       fun isHeaderStarted(line: String): Boolean {
            val trimmedLine = line.trim()
            if(trimmedLine.startsWith("#") || trimmedLine.startsWith("<")) return false

            val tokens = splitToTokens(trimmedLine)
            return tokens.getOrNull(1) == ":"
        }

        private fun splitToTokens(string: String) =   string.trim().replace(":", " : ").split(" ").map { it.trim() }.filter { it.isNotBlank() }
    }

    override fun isHeaderStarted(line: String): Boolean {
        return Companion.isHeaderStarted(line)
    }



    override fun parseHeader(header: String, element: ISmlElement): XscTransaction<ISmlElement> {
        val name = header.substringBefore(":").trim()
        if(header.trim().endsWith(":")) return XscTransaction(name, element)

        val sxfxSrt = header.substringAfter(":").substringBefore("*").trim()
        val comment = header.substringAfter("*", "").trim()
        val sxfx = SxFx.Companion.from(sxfxSrt)

        return XscTransaction(sxfx, name, comment, element)
    }
}