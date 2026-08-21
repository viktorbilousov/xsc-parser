//package com.systema.kotlin.xsc
//
//import org.vib.sml.ISmlElement
//import org.vib.toolbox.TSUtil
//import org.vib.toolbox.getFiles
//import org.vib.toolbox.ignoreException
//import com.systema.kotlin.xsc.jtester.JTesterScenarioSml
//import com.systema.kotlin.xsc.jtester.JTesterTools
//import com.systema.kotlin.xsc.parser.eqs.EqsParser
//import com.systema.kotlin.xsc.parser.XSCReader
//import com.systema.kotlin.xsc.parser.jtester.jtesterFileReader
//import com.systema.kotlin.xsc.writer.impl.extractor.XscBasedDetailsTextExtractor
//import com.systema.kotlin.xsc.writer.impl.filters.RecordFiltersCollection
//import com.systema.kotlin.xsc.writer.impl.filters.transactions
//import io.kotest.matchers.comparables.shouldBeGreaterThan
//import io.kotest.matchers.shouldBe
//import org.junit.jupiter.api.Test
//import org.vib.parser.sml.reader.SmlParser
//import java.io.File
//import java.time.ZoneId
//import java.time.format.DateTimeFormatter
//
//class EqsLogsHelperTest {
//    @Test
//    fun `should read logs and create summary without xsc`(){
//       val helper=  EqsLogsHelper.configure {
//            this.fileReader {
//                this.fileParser = EqsParser.eqsFileParser
//                this.dataFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss.SSS").withZone(ZoneId.systemDefault())
//            }
//
//        }.pipeline()
//        val files = getFiles("src\\test\\resources\\eqs\\*")
//
//        val result = helper.loadFiles(files)
//            .filter(RecordFiltersCollection.transactions(true, false))
////            .filterByNumber(100)
//            .createLogsSummary()
//            .writeLogsSummaryTo(File("src\\test\\resources\\summary.txt"))
//            .result()
//
//        println(result.summary!!.split("\n").take(10).joinToString("\n"))
//
//        val summary: String = result.summary!!
//
//        summary.split("\n").size shouldBeGreaterThan 100
//
//    }
//
//
//    @Test
//    fun `should read logs and create summary with xsc`(){
//
//        val xscData = XSCReader.read(File("src\\test\\resources\\xsc\\eqs-scia-scan200.xsc")).asEqsXscData
//
//        val helper=  EqsLogsHelper.configure {
//            this.fileReader {
//                this.fileParser = EqsParser.eqsFileParser
//                this.dataFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss.SSS").withZone(ZoneId.systemDefault())
//            }
//            summary {
//                applyDefaultExtractor()
//                applyDefaultColumns()
//                addExtractor(XscBasedDetailsTextExtractor(xscData))
//            }
//
//        }.pipeline()
//        val files = getFiles("src\\test\\resources\\eqs\\*")
//
//        val result = helper.loadFiles(files)
//            .filter(RecordFiltersCollection.transactions(true, false))
//            .map { ignoreException {  EqsXscUtils.applyNameOfVariablesToEvent(xscData, it.content as ISmlElement) }; it }
////            .filterByNumber(100)
//            .createLogsSummary()
//            .writeLogsSummaryTo(File("src\\test\\resources\\summary-xsc.txt"))
//            .result()
//
//        println(result.summary!!.split("\n").take(10).joinToString("\n"))
//
//        val summary: String = result.summary!! as String
//
//        summary.lines().size shouldBeGreaterThan 100
//    }
//
//
//
//    @Test
//    fun `should read logs and create Jtester Sequence with xsc`(){
//
//        val xscData = XSCReader.read(File("src\\test\\resources\\xsc\\eqs-scia-scan200.xsc")).asEqsXscData
//        val jtesterFile = File("src\\test\\resources\\jtester\\emptyJtester.xsc")
//        val newJtesterFile = File("src\\test\\resources\\jtester-out\\jtester-out.xsc")
//
//        newJtesterFile.delete()
//
//        val helper = EqsLogsHelper.configure {
//            this.fileReader {
//                this.fileParser = EqsParser.eqsFileParser
//                this.dataFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss.SSS").withZone(ZoneId.systemDefault())
//            }
//            summary {
//                applyDefaultExtractor()
//                applyDefaultColumns()
//                addExtractor(XscBasedDetailsTextExtractor(xscData))
//            }
//
//        }.pipeline()
//        val files = getFiles("src\\test\\resources\\eqs\\*")
//
//        val formatter = TSUtil.TIME_FORMAT_EQC_EQS_LOG_FILES
//        //2024/01/09 13:12:16.213
//        //2024/01/09 15:04:46.721
//
//
//        val result = helper.loadFiles(files)
//            .filter(RecordFiltersCollection.transactions(true, false))
//            .map { ignoreException {  EqsXscUtils.applyNameOfVariablesToEvent(xscData, it.content as ISmlElement) }; it }
////            .filterByNumber(100)
//            .createLogsSummary()
//            .writeLogsSummaryTo(File("src\\test\\resources\\out-scenario\\summary.txt"))
//            .createScenario(
//                from = TSUtil.parseTs("2024/01/09 12:12:16.213", formatter, ZoneId.systemDefault()),
//                to = TSUtil.parseTs("2024/01/09 14:04:46.721", formatter, ZoneId.systemDefault())
//            )
//            .writeScenarioToFile(File("src\\test\\resources\\out-scenario"))
//            .applyScenarioToJtester(inJtesterFile = jtesterFile, outJtesterFile = newJtesterFile)
//            .result()
//
//
//        println(result.scenario!!.toString(true))
//
//        // validate
//        val newJtesterXsc = JTesterTools.jtesterFileReader.read(newJtesterFile)
//        val scenario = newJtesterXsc["SCENARIOS"]!!.asSmlList.getAsList(0)
//
//        /**
//         *              < A '#42' 'wait' '50' '' ''  '' >
//         *             < A 'S6F11_SC_E4050_E_4050_1 | S6F12_SC_E4050_E_4050_1_reply' '' '' '' ''  '' >
//         *             < A '#43' 'wait' '50' '' ''  '' >
//         *             < A 'S6F11_SC_E4047_E_4047 | S6F12_SC_E4047_E_4047_reply' '' '' '' ''  '' >
//         */
//
//        val firstPause = scenario.getAsObject(0)  as JTesterScenarioSml
//        val firstEvent = scenario.getAsObject(1) as JTesterScenarioSml
//        val secondPause = scenario.getAsObject(2)  as JTesterScenarioSml
//        val secondEvent = scenario.getAsObject(3)  as JTesterScenarioSml
//
//
//        firstPause.name shouldBe "'#42' 'wait' '50' '' ''  '' "
//        secondPause.name shouldBe "'#43' 'wait' '50' '' ''  '' "
//        firstEvent.name shouldBe "'S6F11_SC_E4050_E_4050_1 | S6F12_SC_E4050_E_4050_1_reply' '' '' '' ''  '' "
//        secondEvent.name shouldBe "'S6F11_SC_E4047_E_4047 | S6F12_SC_E4047_E_4047_reply' '' '' '' ''  '' "
//
//
//        val request =  newJtesterXsc["SC_E4050_E_4050_1"].toString();
//
//
//        val sml = SmlParser.from("< L[3] L3 \n" +
//                "     < U4 DATAID 4050 > * Data ID \n" +
//                "     < U4 CEID 4050 > * Collection event ID \n" +
//                "     < L[1] eventreports \n" +
//                "            < L[2] EventReport \n" +
//                "                      < U4 RPTID 4050 > * Report ID \n" +
//                "                      < L[1] Lb \n" +
//                "                                   < U1 V 4 > * PROCESS_STATE \n" +
//                "                      > \n" +
//                "            > \n" +
//                "     > \n" +
//                " >").toString()
//
//        request shouldBe sml
//
//        val reply =  newJtesterXsc["SC_E4050_E_4050_1_reply"].toString();
//
//        reply shouldBe "< B[1] 0 >"
//
//    }
//
//
//
////    @Test
////    fun case2(){
////        val xsc = File("src\\test\\resources\\eqs-disco-dfg8540.xsc")
////        val data = XSCReader().read(xsc).asEqsXscData;
////        //2024/09/14 17:42:00.173
//////        val from = Instant.MAX
//////        val to = Instant.MAX
////
////        val CASSETTE_PLACED_A = 211;
////        val CASSETTE_REMOVED_A = 210;
////        val CASSETTE_PLACED_B = 221;
////        val CASSETTE_REMOVED_B = 220;
////        val MBC_START_A = 215;
////        val MBC_START_B = 225;
////        val MB_START = 19;
////        val Z1_GRIND_END = 231;
////        val MB_COMPLETE = 233;
////        val MBC_COMPLETE_A = 216;
////        val MBC_COMPLETE_B = 226;
////
////
////        val allowedCeids = listOf(CASSETTE_PLACED_A,
////            CASSETTE_REMOVED_A,
////            CASSETTE_PLACED_B,
////            CASSETTE_REMOVED_B,
////            MBC_START_A,
////            MBC_START_B,
////            MB_START,
////            Z1_GRIND_END,
////            MB_COMPLETE,
////            MBC_COMPLETE_A,
////            MBC_COMPLETE_B).map { Ceid(it) }
////
////        val helper =  EqsLogsHelper.configure{
////            this.fileReader {
////                this.fileParser = EqsParser.eqsFileParser
////                this.dataFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss.SSS").withZone(ZoneId.systemDefault())
////            }
////            this.summary {
////                this.filter = RecordFilter.Filters.smlEvents(eventsOnly = true, allowedCeids = allowedCeids)
////                this.detailsTextExtractor = XscBasedDetailsTextExtractor(data)
////            }
////            this.scenario {
////
////            }
////
////        }
////
////        //2024/09/14 17:42:00.173
////        val timeFormatter = SimpleDateFormat("yyyy/MM/dd HH:mm:ss.SSS")
////        val from : Instant = timeFormatter.parse("2024/09/14 23:35:53.850").toInstant()
////        val to: Instant = timeFormatter.parse("2024/09/15 00:17:14.324").toInstant()
////
////
////        val eqsLogs = getFiles("D:\\documentation\\vischay\\disco grinder\\logs\\EQS - IZBDFG4 - 20240916-000025-2024-09-16\\*")
////        val result = helper.loadFiles(eqsLogs)
////            .createLogsSummary()
////            .createScenario(scenarioName = "A_1_13", from = from, to = to)
////            .execute()
//////        println(result.summary!!.text)
////        result.scenario!!.write(File("out/scenario"))
////        println(result.scenario!!.events.joinToString("\n") { it.header })
////
////    }
//}
