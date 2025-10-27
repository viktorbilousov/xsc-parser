//package xsc
//
//
//import org.vib.sml.transaction.*
//import org.vib.toolbox.createNewFileIfNotExists
//import org.vib.toolbox.getFiles
//import org.vib.toolbox.wrapToList
//import com.systema.kotlin.xsc.jtester.IScenarioBuilder
//import com.systema.kotlin.xsc.jtester.JTesterScenarioFabric
//import com.systema.kotlin.xsc.jtester.scenario.ScenarioDebugEntry
//import com.systema.kotlin.xsc.model.Ceid
//import com.systema.kotlin.xsc.parser.EqsParser
//import com.systema.kotlin.xsc.parser.helpers.readAndParseTime
//import com.systema.kotlin.xsc.tools.writeToFile
//import com.systema.kotlin.xsc.writer.addSmlPrinter
//import com.systema.kotlin.xsc.writer.impl.filters.smlEvents
//import java.io.File
//import java.time.ZoneId
//import java.time.format.DateTimeFormatter
//import kotlin.test.Test
//
//class ScenarioBuilderTest {
//
//    @Test
//    fun `should create a scenario`(){
//
//        val reader = EqsParser.eqsFileParser
//
//        val formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss.SSS").withZone(ZoneId.systemDefault())
//
//        val writer: RecordsWriter<IDefaultSmlTransaction<*>> = RecordsWriter{
//            addSmlPrinter<IDefaultSmlTransaction<*>>(filter = RecordFilter.Filters.smlEvents(
//                allowedCeids = listOf(6152, 6252, 6151, 6251, 6051, 6052, 6147, 6247, 6148, 6248, 6321, 6421, 6322, 6422, 6323, 6423, 4005, 4006, 6201, 6101).map { Ceid(it) },
//                eventsOnly = true
//            ))
//        }
//
//        val files = getFiles("src\\test\\resources\\eqs\\**").first().wrapToList()
//
//        val transactions = reader.readAndParseTime(files, formatter, sort = true)
//        val group2Transactions = RecordsWriterHelper.replaceFilesToGroups(transactions).filter { it.value.isNotEmpty() }
//        val map = TransactionsUtils.sortMapByTime(group2Transactions)
//
//        val result = writer.printSortedGrouped(map)
//
//        val logs = File("./src/test/resources/logs/logs.txt")
//        logs.parentFile.mkdirs()
//        logs.createNewFileIfNotExists()
//        logs.writeText(result.text)
//
//        @Suppress("UNCHECKED_CAST")
//
//
//        val transactionsList = result.entriesToNumberedMap()
//
//       val scenariosCollection = JTesterScenarioFabric.createScenario(transactionsList, "Test"){
//            splitBefore{ceid, _, _,_ -> ceid.id.toInt() in listOf(6147, 6247) }
//            putEntryAfter(ScenarioDebugEntry(), IScenarioBuilder.EventSelector.all)
//            pauseInterval = 100
//        }
//
//        println(scenariosCollection.toString(true))
////        println(scenariosCollection.toString())
//
//
//        scenariosCollection.writeToFile("src\\test\\resources\\scenario")
//
////
////        val jtester = JTesterTools.readConfigFile(File("C:\\Users\\bilousov\\IdeaProjects\\toolbox\\xsc\\src\\test\\resources\\jtester-850lt.xsc"))
////
////        JTesterTools.applyScenarios(jtester, scenariosCollection)
////        println("Applied!")
////
////        JTesterTools.writeConfig(jtester, File("C:\\Users\\bilousov\\IdeaProjects\\toolbox\\xsc\\src\\test\\resources\\jtester-850lt-new.xsc"))
//
//    }
//}