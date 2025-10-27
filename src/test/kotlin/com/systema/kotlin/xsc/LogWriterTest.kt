//package xsc
//
//d
//import org.vib.sml.transaction.IDefaultSmlTransaction
//import org.vib.sml.transaction.TransactionsUtils
//import org.vib.toolbox.getFiles
//import com.systema.kotlin.xsc.parser.EqsParser
//import com.systema.kotlin.xsc.parser.helpers.readAndParseTime
//import com.systema.kotlin.xsc.tools.S6F11W
//import com.systema.kotlin.xsc.writer.impl.filters.smlEvents
//import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
//import io.kotest.matchers.ints.shouldBeGreaterThan
//import io.kotest.matchers.shouldBe
//import org.junit.jupiter.api.Test
//import java.time.ZoneId
//import java.time.format.DateTimeFormatter
//
//class LogWriterTest {
//
//
//
//    @Test
//    fun `should read files`(){
//        val reader = EqsParser.eqsFileParser
//        val formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss.SSS").withZone(ZoneId.systemDefault())
//        val files = getFiles("src\\test\\resources\\eqs\\**")
//        val transactions = reader.readAndParseTime(files, formatter, sort = true)
//        val group2Transactions = RecordsWriterHelper.replaceFilesToGroups(transactions).filter { it.value.isNotEmpty() }
//        val map = TransactionsUtils.sortMapByTime(group2Transactions)
//        println(map.mapValues { it.value.size })
//        map.keys shouldContainExactlyInAnyOrder listOf(
//            "eqs-2037_007.log",
//            "eqs-2037_006.log", "eqs-2037_005.log",
//            "eqs-2037_004.log", "eqs-2037_003.log",
//            "eqs-2037_002.log", "eqs-2037_001.log")
//
//        map.values.size shouldBeGreaterThan 0
//    }
//
//    @Test
//    fun `should write logs summary`(){
//
//
//        val reader = EqsParser.eqsFileParser
//        val formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss.SSS").withZone(ZoneId.systemDefault())
//        val files = getFiles("src\\test\\resources\\eqs\\eqs-2037_001.log")
//        val transactions = reader.readAndParseTime(files, formatter, sort = true)
//        val group2Transactions = RecordsWriterHelper.replaceFilesToGroups(transactions).filter { it.value.isNotEmpty() }
//        val map = TransactionsUtils.sortMapByTime(group2Transactions)
//
//        val writer :RecordsWriter<IDefaultSmlTransaction<*>> = RecordsWriter{
//            //        addSmlPrinter()
//            //        useTokenizer(DefaultTokenizer<IDefaultSmlTransaction<*>>(detailsExtractor = RecordTextExtractor.Extractors.smlTransactions(null))){
//            //            this.whenRecord{ true }
//            //        }
//            addSmlPrinter<IDefaultSmlTransaction<*>>(allowedTransactions = null)
//        }
//
//        val result = writer.printSortedGrouped(map)
//        println(result.text)
//        result.records.size shouldBeGreaterThan 0
//
//    }
//
//
//    @Test
//    fun `should write logs summary with events`(){
//
//        val reader = EqsParser.eqsFileParser
//        val formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss.SSS").withZone(ZoneId.systemDefault())
//        val files = getFiles("src\\test\\resources\\eqs\\eqs-2037_001.log")
//        val transactions = reader.readAndParseTime(files, formatter, sort = true)
//        val group2Transactions = RecordsWriterHelper.replaceFilesToGroups(transactions).filter { it.value.isNotEmpty() }
//        val map = TransactionsUtils.sortMapByTime(group2Transactions)
//
//        val writer :RecordsWriter<IDefaultSmlTransaction<*>> = RecordsWriter{
//            addSmlPrinter<IDefaultSmlTransaction<*>>(allowedTransactions = null, filter = RecordFilter.Filters.smlEvents(eventsOnly = true) )
//        }
//
//        val result = writer.printSortedGrouped(map)
//        println(result.text)
//        result.records.size shouldBeGreaterThan 0
//        result.records.map { it.entry.sxfx  }.firstOrNull { it != S6F11W } shouldBe null
//
//    }
//
//}