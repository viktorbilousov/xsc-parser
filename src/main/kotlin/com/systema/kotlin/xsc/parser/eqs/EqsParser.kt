package com.systema.kotlin.xsc.parser.eqs

import org.vib.sml.transaction.IDefaultSmlTransaction
import org.vib.logs.reader.IStreamReader
import org.vib.logs.reader.StreamReader
import org.vib.parser.sml.stream.RegexTransactionDeserializer

object EqsParser {

    val eqsTransactionParser = RegexTransactionDeserializer {
        line { "$TIME  - PID:(.*?)\\(transaction ID:$ID\\)" }
        line { ": $SxFx \\* $NAME" }
    }

    val eqsTransactionParserSendingToEqp = RegexTransactionDeserializer {
        line { "$TIME  - PID:" }
        line { ": $SxFx" }
    }


    val eqsFileParser : IStreamReader<IDefaultSmlTransaction<*>> = StreamReader(IDefaultSmlTransaction::class.java) {
        useParser(eqsTransactionParser, "EqsTransactionParser") {
            whenLines {
                currentLine {
                    it.contains("(transaction ID") && it.contains("VfeiEventHandler")
                }
            }
        }



        useParser(eqsTransactionParserSendingToEqp, "EqsTransactionParserSendingToEqp") {
            whenLines {
                currentLine {
                    it.contains("GemServiceHelper") && (it.contains("sending to equipment") || it.contains("receiving from equipment"))
                }
            }
        }

    }
}