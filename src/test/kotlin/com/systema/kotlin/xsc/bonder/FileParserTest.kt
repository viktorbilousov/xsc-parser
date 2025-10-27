package com.systema.kotlin.xsc.bonder


import org.vib.sml.transaction.IDefaultSmlTransaction
import org.vib.toolbox.IParser
import org.vib.toolbox.StringStreamReader
import org.vib.toolbox.getFiles
import io.kotest.matchers.shouldNotBe
import org.junit.jupiter.api.Test
import org.vib.logs.model.DataSource
import org.vib.logs.reader.StreamReader
import org.vib.logs.utils.StreamReaderCoroutinesUtils
import org.vib.sml.stream.RegexTransactionDeserializer
import java.io.InputStream
import java.io.Reader
import kotlin.time.ExperimentalTime
import kotlin.time.measureTime
import kotlin.time.measureTimedValue

class FileParserTest {

    /*
    03.08.2023 00:00:01: H <-- E [0x000F5753]
    S6F11 W :  Unknown
    <L [3]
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
    >.
     */
    val secsTransactionParser = RegexTransactionDeserializer{
        line { "$TIME\\: H(.*?)\\[$ID\\]" }
        line { "$SxFx \\:  ${NAME}" }
    }


    val dummyParser : IParser<out Any> = object : IParser<Any> {
        var cnt = 0
        override fun parse(inputStream: InputStream): Any {
            return parse(inputStream.reader())
        }

        override fun parse(reader: Reader): Any {
            reader.read()
            return "hello"
        }
    }

    @OptIn(ExperimentalTime::class)
//    @Test
    fun parseSecsFile(){
        val fileParser = StreamReader(IDefaultSmlTransaction::class.java){
            useParser(secsTransactionParser) {
                whenLines {
                    currentLine { it.contains("H <-- E") || it.contains("E --> H") }
                }
            }
        }
        val file = getFiles("src\\test\\resources\\EVGBonderHost_3-08-2023.log").map { DataSource.of(it) }

        val value =  measureTimedValue { StreamReaderCoroutinesUtils.readAllToMap(StreamReaderCoroutinesUtils.Input(fileParser, file))}
        println(value.duration)
        println(value.value.entries.sumOf { it.value.size })
        value.value.entries.sumOf { it.value.size } shouldNotBe 0
    }

}