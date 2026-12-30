// Disabled: JTesterSmlParser / JTesterTools.jtesterFileReader are commented out in main (not ported to sml 2.x).
//package com.systema.kotlin.xsc.parser.jtester
//
//import com.systema.kotlin.xsc.jtester.JTesterScenarioSml
//import com.systema.kotlin.xsc.jtester.JTesterTools
//import io.kotest.matchers.shouldBe
//import java.io.File
//import kotlin.test.Test
//
//class JTesterSmlParserTest {
//
//
//    @Test
//    fun test(){
//
//        val jtesterFile = File("src/test/resources/jtester/jtester-850lt.xsc")
//        // validate
//        val jtesterXsc = JTesterTools.jtesterFileReader.read(jtesterFile)
//
//
//        val lines = jtesterFile.readLines()
//        val lineFrom = lines.indexOfLast { it -> it.contains("SCENARIOS: S30F1") }
//        val linesTo = lines.indexOfLast { it -> it.contains("EVENTS: S30F2") }
//        val cnt = lines.subList(lineFrom, linesTo).count { it.contains("<L") } - 1
//
//
//       jtesterXsc["SCENARIOS"]!!.asSmlList.size shouldBe cnt
//
//    }
//
//
//    @Test
//    fun `should parse scenario`(){
//
//        val scenarious = "" +
//                "SCENARIOS: S30F1\n" +
//                "<L\n" +
//                "\t<L Test * Sorted by time, begin=2024-01-09T12:12:16:594Z, end=2024-01-09T14:04:46:705Z\n" +
//                "\t\t<A '#42' 'wait' '50' '' '' >\n" +
//                "\t\t<A 'S6F11_SC_E4050_E_4050_1 | S6F12_SC_E4050_E_4050_1_reply' '' '' '' '' > *  2024-01-09T12:12:16;594Z  E_4050_1 [4050] #42\n" +
//                "\t\t<A '#43' 'wait' '50' '' '' >\n" +
//                "\t\t<A 'S6F11_SC_E4047_E_4047 | S6F12_SC_E4047_E_4047_reply' '' '' '' '' > *  2024-01-09T12:12:16;611Z  E_4047 [4047] #43\n" +
//                "\t\t<A '#44' 'wait' '50' '' '' >\n" +
//                "\t\t<A 'S6F11_SC_E6021_E_6021 | S6F12_SC_E6021_E_6021_reply' '' '' '' '' > *  2024-01-09T14:04:09;189Z  E_6021 [6021] #512\n" +
//                "\t\t<A '#45' 'wait' '50' '' '' >\n" +
//                "\t\t<A 'S6F11_SC_E6201_E_6201 | S6F12_SC_E6201_E_6201_reply' '' '' '' '' > *  2024-01-09T14:04:16;579Z  E_6201 [6201] #516" +
//                ">\n" +
//                ">";
//        // validate
//        val jtesterXsc = JTesterTools.jtesterFileReader.readString(scenarious)
//
//        val scenario = jtesterXsc["SCENARIOS"]!!.asSmlList.getAsList(0)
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
//        firstPause.name shouldBe "'#42' 'wait' '50' '' '' "
//        secondPause.name shouldBe "'#43' 'wait' '50' '' '' "
//        firstEvent.name shouldBe "'S6F11_SC_E4050_E_4050_1 | S6F12_SC_E4050_E_4050_1_reply' '' '' '' '' "
//        secondEvent.name shouldBe "'S6F11_SC_E4047_E_4047 | S6F12_SC_E4047_E_4047_reply' '' '' '' '' "
//
//
//    }
//
//    @Test
//    fun `should parse many scenarios`(){
//
//        val scenarious = "\n" +
//                "SCENARIOS: S30F1\n" +
//                "<L\n" +
//                "   <L ALIGNER1_STATE_CHANGE\n" +
//                "       <A 'S6F11_ERS_ALIGNER1_STATUS | S6F12_ERA_ALIGNER1_STATUS' '' '' '' '' >\n" +
//                "   >\n" +
//                "   <L CALIBRATION_DONE\n" +
//                "       <A '#' 'wait' '1000' '' '' >\n" +
//                "       <A 'S6F11_ERS_CALIBRATION_DATA | S6F12_ERA_CALIBRATION_DATA' '' '' '' '' >\n" +
//                "   >\n" +
//                "   <L CARRIER1_ARRIVED\n" +
//                "       <A 'S6F11_ERS_CARRIER1_ARRIVED | S6F12_ERA_CARRIER1_ARRIVED' 'set' '\$CARRIER1_STATUS=1' '' '' >\n" +
//                "   > " +
//                ">" +
//                ".";
//        // validate
//        val jtesterXsc = JTesterTools.jtesterFileReader.readString(scenarious)
//
//        val scenario = jtesterXsc["SCENARIOS"]!!.asSmlList
//
//        /**
//         *              < A '#42' 'wait' '50' '' ''  '' >
//         *             < A 'S6F11_SC_E4050_E_4050_1 | S6F12_SC_E4050_E_4050_1_reply' '' '' '' ''  '' >
//         *             < A '#43' 'wait' '50' '' ''  '' >
//         *             < A 'S6F11_SC_E4047_E_4047 | S6F12_SC_E4047_E_4047_reply' '' '' '' ''  '' >
//         */
//
//        val first = scenario.getAsList(0).getAsObject(0)
//        first.name.trim() shouldBe "'S6F11_ERS_ALIGNER1_STATUS | S6F12_ERA_ALIGNER1_STATUS' '' '' '' ''"
//
//
//        val second = scenario.getAsList(1).getAsObject(1)
//        second.name.trim() shouldBe "'S6F11_ERS_CALIBRATION_DATA | S6F12_ERA_CALIBRATION_DATA' '' '' '' ''"
//
//        val third = scenario.getAsList(2).getAsObject(0)
//        third.name.trim() shouldBe "'S6F11_ERS_CARRIER1_ARRIVED | S6F12_ERA_CARRIER1_ARRIVED' 'set' '\$CARRIER1_STATUS=1' '' ''"
//
//    }
//}
