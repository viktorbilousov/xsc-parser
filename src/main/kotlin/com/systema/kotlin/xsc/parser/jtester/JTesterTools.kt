//package com.systema.kotlin.xsc.parser.jtester
//
//import org.vib.sml.ISmlList
//import org.vib.sml.ISmlElement
//import org.vib.sml.SmlList
//import com.systema.kotlin.xsc.data.XscData
//import com.systema.kotlin.xsc.jtester.JTesterTools
//import com.systema.kotlin.xsc.jtester.scenario.JTesterScenariosCollection
//import com.systema.kotlin.xsc.jtester.scenario.ScenarioEvent
//import com.systema.kotlin.xsc.parser.XSCReader
//import org.vib.logs.model.DataSource
//import org.vib.parser.sml.reader.SmlParser
//import org.vib.parser.sml.stream.ISmlDeserializer
//import java.io.File
//import java.util.logging.Logger
//import kotlin.collections.getOrPut
//
//
//
//private val logger = Logger.getLogger("JTesterTools")
//
//fun JTesterTools.readConfigFile(file: File): XscData {
//    return jtesterFileReader.read(file)
//}
//
//private val _jtesterFileReader = XSCReader(JTesterSmlParser.instance)
//private val _parser = JTesterSmlParser()
//
//val JTesterTools.jtesterFileReader get() = _jtesterFileReader
//val JTesterTools.parser get() = _parser
//
//fun JTesterTools.applyScenario(xscFile: File, collection: JTesterScenariosCollection, copyOriginal: Boolean, parser: ISmlDeserializer = JTesterSmlParser.instance){
//    val xsc = readConfigFile(xscFile)
//    if(copyOriginal){
//        val copyFile = File(xscFile.parentFile, xscFile.nameWithoutExtension + "-" + "copy" + xscFile.extension)
//        if(!copyFile.exists()) {
//            xscFile.copyTo(copyFile)
//        }
//    }
//    applyScenarios(xsc, collection, parser)
//    xsc.writeToFile(xscFile)
//}
//
//fun JTesterTools.applyScenarios(data: XscData, collection: JTesterScenariosCollection, deserializer: ISmlDeserializer = JTesterSmlParser.instance){
//    val scenarios = collection.scenarios
//    val events = collection.events
//    val eventsToAdd = mutableListOf<ScenarioEvent>()
//
//    //SCENARIOS: S30F1
//    /*
//    <L
//       <L ALIGNER1_STATE_CHANGE
//           <A 'S6F11_E119_MaterialReceived | S6F11_E119_MaterialReceived' '' '' '' '' >
//       >
//       ...
//     >
//     */
//
//    @Suppress("UNCHECKED_CAST")
//
//    val sectionName = XscData.XscSection.from("SCENARIOS: S30F1")
//
//    val scenariosSection = data.sections.getOrPut(sectionName) { SmlList<ISmlList<ISmlElement>>() }.asSmlList as ISmlList<ISmlList<ISmlElement>>
//
//    val scenariosNames = scenariosSection.asSmlList.toList().map { it.name }
//    val parser = SmlParser(deserializer);
//
//    scenarios.filterNot { it.name in scenariosNames }.forEach {
//        eventsToAdd.addAll(it.entry.filterIsInstance<ScenarioEvent>())
//        val sml = parser.parseNext(DataSource.of(it.toString()))!!.asSmlList as ISmlList<ISmlElement>
//        scenariosSection.add(sml)
//    }
//
//    for (event in eventsToAdd) {
//        if(data.sections.keys.any { it.toString() == event.requestTransactionName }) continue
//        val eventSml = events.first { it.name == event.requestEventName }
//        val replySml = events.first { it.name == event.replyEventName }
//        data[event.requestEventName + ": S6F11 W"] = eventSml.content
//        data[event.replyEventName + ": S6F12"] = replySml.content
//    }
//
//}
//
//
//
//private val loggerCollection = Logger.getLogger("JTesterScenariosCollection")
//
//fun JTesterScenariosCollection.write(                outputFolder: File,
//                                                     scenariosFileName : String ="scenarios.txt",
//                                                     eventsFileName : String = "events.txt",
//)
//{
//    JTesterTools.writeScenario(this, outputFolder, scenariosFileName, eventsFileName)
//}
//
//
//fun JTesterScenariosCollection.apply(
//    jtesterFile: File,
//    overwrite: Boolean = false,
//    copyOriginal: Boolean = true
//)
//{
//    return this.apply(jtesterFile, jtesterFile, overwrite, copyOriginal)
//}
//
//
//fun JTesterScenariosCollection.apply(
//    sourceJtesterFile: File,
//    outputJtesterFile: File,
//    overwrite: Boolean = false,
//    copyOriginal: Boolean = true
//)
//{
//    require(sourceJtesterFile.exists()) {"${sourceJtesterFile.absolutePath} is not exists!"}
//    val sc = this
//    val data = JTesterTools.jtesterFileReader.readString(sourceJtesterFile.readText())
//
//    if(sc.scenarios.isEmpty()){
//        loggerCollection.warning("Scenarios list is empty")
//        return
//    }
//
//    JTesterTools.applyScenarios(data, sc)
//    JTesterTools.writeConfig(data, outputJtesterFile, overwrite, copyOriginal)
//
//    loggerCollection.info("Updated configs ${outputJtesterFile.parentFile}")
//}
//
//
//fun JTesterScenariosCollection.apply(
//    jtesterXsc: XscData,
//    outputFile: File,
//    overwrite: Boolean = false,
//    copyOriginal: Boolean = true
//)
//{
//
//    if(this.scenarios.isEmpty()){
//        loggerCollection.warning("Scenarios list is empty")
//        return
//    }
//
//    JTesterTools.applyScenarios(jtesterXsc, this)
//    JTesterTools.writeConfig(jtesterXsc, outputFile, overwrite, copyOriginal)
//
//    loggerCollection.info("Updated configs ${outputFile.parentFile}")
//}
