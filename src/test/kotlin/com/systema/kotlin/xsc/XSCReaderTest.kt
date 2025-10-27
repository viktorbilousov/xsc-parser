package com.systema.kotlin.xsc

import org.vib.toolbox.getFiles
import com.systema.kotlin.xsc.parser.jtester.JTesterSmlParser
import com.systema.kotlin.xsc.parser.XSCReader
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import org.vib.logs.model.DataSource
import org.vib.logs.pipeline.context.PipelineExecutionContext
import org.vib.logs.utils.SimpleStreamDeserializerReader
import java.io.File
import java.util.stream.Stream

class XSCReaderTest {

    val jtesterExample = """   <L CARRIER_SCAN_DONE
       <A '#' 'add' '%CEID_SCAN_INFOAND=%NEXT_SCAN_PORT' '' '' >
       <A '#' 'multiply' '%RPTID_SCAN_INFO*=%NEXT_SCAN_PORT' '' '' >
       <A '#' 'if' '%NEXT_SCAN_PORT==1' 'set' '%SCAN_MAP=%SCAN_MAP1' >
       <A '#' 'if' '%NEXT_SCAN_PORT==2' 'set' '%SCAN_MAP=%SCAN_MAP2' >
       <A '#' 'if' '%NEXT_SCAN_PORT==3' 'set' '%SCAN_MAP=%SCAN_MAP3' >
       <A '#' 'if' '%NEXT_SCAN_PORT==4' 'set' '%SCAN_MAP=%SCAN_MAP4' >
       <A '#' 'if' '%NEXT_SCAN_PORT==5' 'set' '%SCAN_MAP=%SCAN_MAP5' >
       <A '#' 'if' '%NEXT_SCAN_PORT==6' 'set' '%SCAN_MAP=%SCAN_MAP6' >
       <A '#' 'if' '%NEXT_SCAN_PORT==7' 'set' '%SCAN_MAP=%SCAN_MAP7' >
       <A '#' 'add' '%RPTID_SCAN_INFOAND=200' '' '' >
       <A '#' 'wait' '1000' '' '' >
       <A 'S6F11_ERS_CARRIER_SCAN_INFO | S6F12_ERA_CARRIER_SCAN_INFO' '' '' '' '' >
       <A '#' 'if' '%NEXT_SCAN_PORT==1' 'set' '%CARRIER1_STATUS=17' >
       <A '#' 'if' '%NEXT_SCAN_PORT==2' 'set' '%CARRIER2_STATUS=17' >
       <A '#' 'if' '%NEXT_SCAN_PORT==3' 'set' '%CARRIER3_STATUS=17' >
       <A '#' 'if' '%NEXT_SCAN_PORT==4' 'set' '%CARRIER4_STATUS=17' >
       <A '#' 'if' '%NEXT_SCAN_PORT==5' 'set' '%CARRIER5_STATUS=17' >
       <A '#' 'if' '%NEXT_SCAN_PORT==6' 'set' '%CARRIER6_STATUS=17' >
       <A '#' 'if' '%NEXT_SCAN_PORT==7' 'set' '%CARRIER7_STATUS=17' >
       <A '#' 'if' '%NEXT_SCAN_PORT==8' 'set' '%CARRIER8_STATUS=17' >
       <A '#' 'increment' '%SCAN_PORT_INDEX' '' '' >
       <A '#' 'set' '%CEID_SCAN_INFO=219' '' '' >
       <A '#' 'set' '%RPTID_SCAN_INFO=2' '' '' >
       <A '#' 'call' 'CARRIER_SCAN_START' '' '' >
   >""".replace("%", "$")


    private val COLLECTIONEVENT_VARIABLES = """

//section collectionevents of the equipment

COLLECTIONEVENT_VARIABLES:
<L
	//<SecsType [SecsName] {VfeiName="<name>" [SecsType="<type>"]|default:SecsType [EventLevel8="<name|default:Report>"]} SecsValue> [* description]
	//internal used events, which allways have to be defined! Never change the negativ values!!
	<V CEID {VfeiName="RESTART" SecsType="A" EventLevel8="Restart"}  '-1'> * description
	<V CEID{ VfeiName="COM_DISABLE" EventLevel8="COM_DISABLE" }  '-2'> * description
	<V CEID{VfeiName="COM_ENABLE" EventLevel8="COM_ENABLE"}  '-3'> * description
	<V CEID{VfeiName="UNRECOGNIZED_DEVICE_ID"  }  '-4'> * S9F1 occurred
	<V CEID{VfeiName="UNRECOGNIZED_STREAM_TYPE"  }  '-5'> * S9F3 occurred
	<V CEID{VfeiName="UNRECOGNIZED_FUNCTION_TYPE"  }  '-6'> * S9F5 occurred
	<V CEID{VfeiName="ILLEGAL_DATA"  }  '-7'> * S9F7 occurred
	<V CEID{VfeiName="TRANSACTION_TIMER_TIMEOUT"  }  '-8'> * S9F9 occurred
	<V CEID{VfeiName="DATA_TOO_LONG"  }  '-9'> * S9F11 occurred
	<V CEID{VfeiName="CONVERSATION_TIMEOUT"  }  '-10'> * S9F13 occurred
	<V CEID{VfeiName="PROGRAM_VERIFICATION"  }  '-11'> * S7F27 occurred
	//events of equipment P63 3.1.  DFG8540 / DFG8560 Event (CEID) List
	<V CEID{VfeiName="CLEANING_STOP"  } '12'> * U4; D;
	<V CEID{VfeiName="WARM_UP_START"  } '13'> * U4; D;
	<V CEID{VfeiName="WARM_UP_COMPLETE"  } '14'> * U4; D;
	<V CEID{VfeiName="WARM_UP_ABORT_PAUSE"  } '15'> * U4; D;
	<V CEID{VfeiName="SYSTEM_INITIAL_START"  } '16'> * U4; D;
	<V CEID{VfeiName="SYSTEM_INITIALIZE_END"  } '17'> * U4; E;
	<V CEID{VfeiName="SYSTEM_INITIALIZE_ABORT"  } '18'> * U4; D;
	<V CEID{VfeiName="WAFER_DETECT_IN_ROBOT_PICK" ReplaceItems="EVENT_ID/A=\"MB_START\"" } '19'> * U4; D;
	<V CEID{VfeiName="COMPLETE_TRANSPORT_TO_POSITION_TABLE"  } '22'> * U4; D; Completed transportation from cassette to position table.
	<V CEID{VfeiName="COMPLETE_WAFER_RECEIVING_BY_ROBOT"  } '23'> * U4; D;  Robot completed wafer receiving from spinner table.
	<V CEID{VfeiName="COMPLETE_TRANSPORT_TO_CASSETTE"  } '24'> * U4; D;  Completed transportation from spinner table to cassette.
	<V CEID{VfeiName="COMPLETE_WAFER_RECEIVING_BY_T_ARM_1"  } '25'> * U4; D; T-arm 1 completed wafer receiving from positioning table.
	<V CEID{VfeiName="COMPLETE_TRANSPORT_TO_CHUCK_TABLE_BY_T_ARM_1"  } '26'> * U4; D; T-arm 1 completed transportation from position table to chuck table.
	<V CEID{VfeiName="COMPLETE_WAFER_RECEIVING_BY_T_ARM_2"  } '27'> * U4; D; T arm 2 completed wafer receiving from chuck table.
	<V CEID{VfeiName="COMPLETE_TRANSPORT_TO_SPINNER_TABLE_BY_T_ARM_2"  } '28'> * U4; D; T-arm 2 completed transportation from chuck table to spinner table.
	<V CEID{VfeiName="COMPLETE_WAFER_RECEIVING_BY_LOADER_LOADER"  } '29'> * U4; D; completed wafer receiving from previous machine.
	<V CEID{VfeiName="COMPLETE_TRANSPORT_TO_CHUCK_TABLE_BY_LOADER"  } '30'> * U4; D; Loader arm completed transportation from outside unit to chuck table.
	<V CEID{VfeiName="COMPLETE_WAFER_RECEIVING_BY_UNLOADER"  } '32'> * U4; E; Unloader completed wafer receiving from spinner table.
	<V CEID{VfeiName="COMPLETE_WAFER_DELIVERY_TO_NEXT_MACHINE_BY_UNLOADER"  } '34'> * U4; E; Unloader completed wafer delivery to next machine.
	<V CEID{VfeiName="COMPLETE_WAFER_DELIVERY_TO_CENTER_TABLE_BY_UNLOADER"  } '36'> * U4; E; Unloader completed wafer delivery to center table.
	<V CEID{VfeiName="PROCESS_IDLE"  } '41'> * U4; D;
	<V CEID{VfeiName="PROCESS_SETUP"  } '42'> * U4; D;
	<V CEID{VfeiName="PROCESS_READY"  } '43'> * U4; D;
	<V CEID{VfeiName="PROCESS_START"  } '44'> * U4; E;
	<V CEID{VfeiName="PROCESS_END"  } '45'> * U4; E;
	<V CEID{VfeiName="PROCESS_PAUSE"  } '46'> * U4; E;
	<V CEID{VfeiName="PROCESS_RESTART"  } '47'> * U4; E;
	<V CEID{VfeiName="PROCESS_RESTART_UNLOAD_MODE"  } '48'> * U4; E;
	<V CEID{VfeiName="PROCESS_RESTART_GP_UNLOAD_MODE"  } '49'> * U4; D;
	<V CEID{VfeiName="ALARM_PAUSE"  } '50'> * U4; D;
	<V CEID{VfeiName="ALARM_RECOVERY"  } '51'> * U4; D;
	<V CEID{VfeiName="ALARM_ABORT"  } '52'> * U4; E;
	<V CEID{VfeiName="ADJUSTMENT"  } '53'> * U4; D;
	<V CEID{VfeiName="PROCESS_START_REQUEST"  } '60'> * U4; E;  (Option) Process Start Request
	<V CEID{VfeiName="PROCESS_RESTART_REQUEST"  } '61'> * U4; E;  (Option) Process Restart Request
	<V CEID{VfeiName="UPLOAD_RECIPE"  } '62'> * U4; E;  (Option) Upload Recipe
	<V CEID{VfeiName="DOWNLOAD_RECIPE"  } '63'> * U4; D;  (Option) Download Recipe
	<V CEID{VfeiName="HOST_MESSAGE_RECOGNIZE"  } '71'> * U4; D; When operator confirmed terminal message.
	<V CEID{VfeiName="PROCESS_PROGRAM_CHANGE"  } '76'> * U4; D; When operator edited recipe.
	<V CEID{VfeiName="PROCESS_PROGRAM_SELECT"  } '77'> * U4; D; When displayed recipe selected.
	<V CEID{VfeiName="EQUIPMENT_OFFLINE"   ReplaceItems="EVENT_ID/A=\"CONTROL_STATE\" CONTROL_STATE/A=\"OFFLINE\""} '81'> * U4; E; transition
	<V CEID{VfeiName="HOST_OFFLINE"   ReplaceItems="EVENT_ID/A=\"CONTROL_STATE\" CONTROL_STATE/A=\"OFFLINE\""} '82'> * U4; E;
	<V CEID{VfeiName="ONLINE_LOCAL"   ReplaceItems="EVENT_ID/A=\"CONTROL_STATE\" CONTROL_STATE/A=\"LOCAL\""} '83'> * U4; E; transition ONLINE/LOCAL
	<V CEID{VfeiName="ONLINE_REMOTE"   ReplaceItems="EVENT_ID/A=\"CONTROL_STATE\" CONTROL_STATE/A=\"REMOTE\""} '84'> * U4; E; transition ONLINE/REMOTE
	<V CEID{VfeiName="ROBOT_WAFER_UNDER_LOADING_IS_LOST"  } '101' > * U4; D;
	<V CEID{VfeiName="POSITIONING_TABLE_WAFER_IS_LOST"  } '102' > * U4; D;
	<V CEID{VfeiName="TRANSFER_ARM_1_WAFER_IS_LOST"  } '103' > * U4; D;
	<V CEID{VfeiName="CHUCK_TABLE_WAFER_BEFORE_GRINDING_IS_LOST"  } '104' > * U4; D;
	<V CEID{VfeiName="Z1_WAFER_AT_THE_Z1_GRINDING_LOCATION_IS_LOST"  } '105'> * U4; D;
	<V CEID{VfeiName="Z2_WAFER_AT_THE_Z2_GRINDING_LOCATION_IS_LOST"  } '106'> * U4; D;
	<V CEID{VfeiName="CHUCK_TABLE_WAFER_AFTER_GRINDING_IS_LOST"  } '107'> * U4; D;
	<V CEID{VfeiName="TRANSFER_ARM_2_WAFER_IS_LOST"  } '108'> * U4; D;
	<V CEID{VfeiName="SPINNER_TABLE_WAFER_IS_LOST"  } '109'> * U4; D;
	<V CEID{VfeiName="ROBOT_WAFER_UNDER_UNLOADING_IS_LOST"  } '110'> * U4; D;
	<V CEID{VfeiName="EXTERNAL_UNLOADER_UNIT_WAFER_IS_LOST"  } '112'> * U4; D;
	<V CEID{VfeiName="AUTO_RECOVERY_START"  } '120'> * U4; D;
	<V CEID{VfeiName="AUTO_RECOVERY_END"  } '121'> * U4; D;
	<V CEID{VfeiName="AUTO_RECOVERY_ABORTED"  } '122'> * U4; D;
	<V CEID{VfeiName="PROCESS_STATE_CHANGE"  } '150'> * U4; D;
  //<V CEID{VfeiName="PPID_T_REQUEST"  } '151'> * U4; D;
	<V CEID{VfeiName="SPOOLING_ACTIVATE"  } '170'> * U4; D;
	<V CEID{VfeiName="SPOOLING_DEACTIVATED"  } '171'> * U4; D;
	<V CEID{VfeiName="SPOOL_TRANSMIT_FAILURE"  } '172'> * U4; D;
	<V CEID{VfeiName="CST_A_MOVEIN_REQUEST"   ReplaceItems="EVENT_ID/A=\"CASSETTE_REMOVED\" PORT_ID/A=\"A\""} '210'> * U4; D;
	<V CEID{VfeiName="CST_A_MOVEIN_COMPELETE"   ReplaceItems="EVENT_ID/A=\"CASSETTE_PLACED\" PORT_ID/A=\"A\""} '211'> * U4; E;
	<V CEID{VfeiName="CST_A_MOVEOUT_REQUEST"  } '212'> * U4; D;
	<V CEID{VfeiName="CST_A_MOVEOUT_COMPLETE"} '213'> * U4; D;
	<V CEID{VfeiName="CST_A_PROCESS_START"   ReplaceItems="EVENT_ID/A=\"MBC_START\" PORT_ID/A=\"A\""} '215'> * U4; E;
	<V CEID{VfeiName="CST_A_PROCESS_END"   ReplaceItems="EVENT_ID/A=\"MBC_COMPLETE\" PORT_ID/A=\"A\""} '216'> * U4; E;
	<V CEID{VfeiName="CST_B_MOVEIN_REQUEST"   ReplaceItems="EVENT_ID/A=\"CASSETTE_REMOVED\" PORT_ID/A=\"B\""} '220'> * U4; D;
	<V CEID{VfeiName="CST_B_MOVEIN_COMPLETE"   ReplaceItems="EVENT_ID/A=\"CASSETTE_PLACED\" PORT_ID/A=\"B\""} '221'> * U4; E;
	<V CEID{VfeiName="CST_B_MOVEOUT_REQUEST"  } '222'> * U4; D;
	<V CEID{VfeiName="CST_B_MOVEOUT_COMPLETE"} '223' > * U4; E;
	<V CEID{VfeiName="CST_B_PROCESS_START"   ReplaceItems="EVENT_ID/A=\"MBC_START\" PORT_ID/A=\"B\""} '225' > * U4; E;
	<V CEID{VfeiName="CST_B_PROCESS_END"   ReplaceItems="EVENT_ID/A=\"MBC_COMPLETE\" PORT_ID/A=\"B\""} '226' > * U4; D;
	<V CEID{VfeiName="Z1_GRIND_START"  } '230' > * U4; D;
	<V CEID{VfeiName="Z1_GRIND_END"   } '231'> * U4; D; ignore first grinding (rough grinding front side); also ignore 3rd grinding (rough grinding rear side)
	<V CEID{VfeiName="Z2_GRIND_START"   } '232'> * U4; D;
	<V CEID{VfeiName="Z2_GRIND_END"   ReplaceItems="EVENT_ID/A=\"MB_COMPLETE\""} '233'> * U4; D; use second grinding (fine grinding front side); use 4th grinding (fine grinding rear side)
	<V CEID{VfeiName="FOUP_A_MAPPING_COMPLETE"  } '302'> * U4; D; (Option) FOUP_A Mapping complete
	<V CEID{VfeiName="FOUP_B_MAPPING_COMPLETE"  } '303'> * U4; D; (Option) FOUP_B Mapping complete
	<V CEID{VfeiName="UNSCHEDULED_DOWNTIME"  } '309'> * U4; E; (Option) Machine Mode Select Event
	<V CEID{VfeiName="UPS_DETECT_ERROR"  } '313'> * U4; E;
	<V CEID{VfeiName="EMO_DETECT_ERROR"  } '314'> * U4; E;
	<V CEID{VfeiName="COMPLETE_WAFER_ID_DATA"  } '318'> * U4; D; (Option) Wafer ID Reader Event
	<V CEID{VfeiName="COMPLETE_EXTERNAL_MEASURE_DATA"  } '319'> * U4; E; (Option) External Measure Event
	<V CEID{VfeiName="PRODUCTION"  } '320'> * U4; E; (Option) Machine Mode Select Event
	<V CEID{VfeiName="ENGINEERING"  } '321'> * U4; E; (Option) Machine Mode Select Event
	<V CEID{VfeiName="STANDBY"  } '322'> * U4; E; (Option) Machine Mode Select Event
	<V CEID{VfeiName="CST_A_ID_DATA"   ReplaceItems="EVENT_ID/A=\"CARRIER_ID_READ\" PORT_ID/A=\"A\""} '500' > * U4; E; (Option) CST-A ID Data
	<V CEID{VfeiName="CST_B_ID_DATA"   ReplaceItems="EVENT_ID/A=\"CARRIER_ID_READ\" PORT_ID/A=\"B\""} '510' > * U4; E; (Option) CST-B ID Data


 	// Soft-1.txt P64
	<V CEID{VfeiName="ALARM_DETECT"  } '268435456' > * U4; E;
 	<V CEID{VfeiName="ALARM_CLEAR"  } '536870912' > * U4; E;
 	<V CEID{VfeiName="LIMIT_EVENT"  } '805306368' > * U4; E;


>
."""

    companion object{
        private val jtesterFolder = "src/test/resources/jtester/*"
        private val eqcFilesFolder ="src/test/resources/xsc/*"

        @JvmStatic
        fun getJtesterXscFiles() : Stream<Arguments> {
            val files = getFiles(jtesterFolder);
            return files.map {
                Arguments.of(it.name, it)
            }.stream()
        }


        @JvmStatic
        fun getEqsXscFiles() : Stream<Arguments> {
            val files = getFiles(eqcFilesFolder);
            return files.filter { it.exists() && it.isFile }.map {
                Arguments.of(it.name, it)
            }.stream()
        }
    }

    @Test
    fun shouldReadJtesterBlock(){
        val instance = JTesterSmlParser()
        val res = SimpleStreamDeserializerReader(instance).parseNext(DataSource.of(jtesterExample))!!
        println(res.toString())
        res.asList.asList.size shouldBe 24
    }


    @Test
    fun shouldRead_COLLECTIONEVENT_VARIABLES(){
        val data = XSCReader().readString(COLLECTIONEVENT_VARIABLES).asEqsXscData
        println(data.collectionEventDefinitions)
        data.collectionEventDefinitions shouldHaveSize 104
    }

    @ParameterizedTest(name = "read xsc file `{0}`")
    @MethodSource("getEqsXscFiles")
    fun shouldReadXscEqsAndDoesNotThrowException(name: String, file: File){
        val data = XSCReader().read(file).asEqsXscData
        println(data.collectionEventDefinitions)
        data.collectionEventDefinitions.size shouldBeGreaterThan  1
        data.reportsCollection.size shouldBeGreaterThan  1
        println(data.toString())
    }


    @ParameterizedTest(name = "read jtester file `{0}`")
    @MethodSource("getJtesterXscFiles")
    fun shouldReadXcsJtesterAndDoesNotThrowException(name: String, file: File){
        val data = XSCReader().read(file)
        println(data.sections)
        data.sections.size shouldBeGreaterThan  1
        println(data.toString())
    }

}