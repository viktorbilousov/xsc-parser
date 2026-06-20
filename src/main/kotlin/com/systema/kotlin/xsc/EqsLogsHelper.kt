//package com.systema.kotlin.xsc
//
//import com.systema.kotlin.xsc.data.XscData
//import com.systema.kotlin.xsc.jtester.JTesterScenarioFabric
//import com.systema.kotlin.xsc.jtester.JTesterTools
//import com.systema.kotlin.xsc.jtester.ScenarioBuilder
//import com.systema.kotlin.xsc.jtester.scenario.JTesterScenariosCollection
//import com.systema.kotlin.xsc.jtester.scenario.ScenarioNameExtractor
//import com.systema.kotlin.xsc.parser.eqs.EqsParser
//import com.systema.kotlin.xsc.parser.jtester.apply
//import com.systema.kotlin.xsc.parser.jtester.applyScenarios
//import com.systema.kotlin.xsc.tools.writeToFile
//import com.systema.kotlin.xsc.writer.TransactionJoinerBuilder
//import com.systema.kotlin.xsc.writer.impl.SmlTransactionsStringifier
//import com.systema.kotlin.xsc.writer.impl.filters.IFilter
//import org.vib.logs.model.DataSource
//import org.vib.logs.model.Input
//import org.vib.logs.reader.IStreamReader
//import org.vib.logs.utils.StreamReaderUtils
//import org.vib.logs.writer.GrouppedListJoiner
//import org.vib.logs.writer.IListStringifier
//import org.vib.sml.ISmlElement
//import org.vib.sml.transaction.IDefaultSmlTransaction
//import org.vib.sml.transaction.ISmlTransaction
//import org.vib.toolbox.NumberedMap
//import org.vib.toolbox.TSUtil
//import org.vib.toolbox.createNewFileIfNotExists
//import org.vib.toolbox.logger
//import java.io.File
//import java.time.Instant
//import java.time.ZoneId
//import java.time.format.DateTimeFormatter
//import kotlin.math.max
//
//open class EqsLogsHelper {
//
//    private var fileParser: IStreamReader<out ISmlTransaction<*>> = EqsParser.eqsFileParser
//    private var scenarioNameSetter: ScenarioNameExtractor = ScenarioNameExtractor.Companion.Extractors.default
//    private var scenarioFileName: String = "scenario.txt"
//    private var eventsFileName: String = "events.txt"
//    private var dataFormatter: DateTimeFormatter = DateTimeFormatter.ISO_DATE_TIME;
//    private var defaultJoiner = TransactionJoinerBuilder.default();
//
//
//
//    companion object {
//        fun configure(configurator: Configurator.() -> Unit) = EqsLogsHelper().configure(configurator)
//    }
//
//    fun configure(configurator: Configurator.() -> Unit): EqsLogsHelper = apply {
//        Configurator(this).configurator()
//    }
//
//    public fun pipeline(): ExecutionPipelineBuilder{
//        return ExecutionPipelineBuilder(this)
//    }
//
//    class Configurator(private val context: EqsLogsHelper) {
//
//
//        fun fileReader(configurator: FileReaderConfigs.() -> Unit) {
//            FileReaderConfigs(context).configurator()
//        }
//
//        fun summary(configurator: TransactionJoinerBuilder.() -> Unit) {
//            context.defaultJoiner = TransactionJoinerBuilder().apply(configurator).build()
//        }
//
//        fun scenario(configurator: ScenarioConfigs.() -> Unit) {
//            ScenarioConfigs(context).configurator()
//        }
//
//        class FileReaderConfigs internal constructor(private val context: EqsLogsHelper) {
//            var fileParser: IStreamReader<out ISmlTransaction<*>>
//                get() = context.fileParser
//                set(value) {
//                    context.fileParser = value
//                }
//
//            var dataFormatter: DateTimeFormatter
//                get() = context.dataFormatter
//                set(value) {
//                    context.dataFormatter = value
//                }
//        }
//
//        class ScenarioConfigs internal constructor(private val context: EqsLogsHelper) {
//            var fileParser: IStreamReader<out ISmlTransaction<*>>
//                get() = context.fileParser
//                set(value) {
//                    context.fileParser = value
//                }
//
//            var scenarioNameSetter: ScenarioNameExtractor
//                get() = context.scenarioNameSetter
//                set(value) {
//                    context.scenarioNameSetter = value
//                }
//
//            var scenarioFileName: String
//                get() = context.scenarioFileName
//                set(value) {
//                    context.scenarioFileName = value
//                }
//
//            var eventsFileName: String
//                get() = context.eventsFileName
//                set(value) {
//                    context.eventsFileName = value
//                }
//        }
//
//    }
//
//    class ExecutionPipelineBuilder internal constructor(private val context: EqsLogsHelper)  {
//
//        private val logger = logger(context)
//
//        private var records: MutableMap<String, MutableList<ISmlTransaction<*>>> = mutableMapOf()
//        private var summary: String? = null
//        private var scenario: JTesterScenariosCollection? = null
//
//        private var startNumber: Int = 1;
//
//
//
//        data class Output(
//            val logs: Map<String, List<ISmlTransaction<*>>>?,
//            val summary: String?,
//            val scenario: JTesterScenariosCollection?
//        )
//
//
//        private fun sortGroups() {
//
//            if(this.records.any { it -> it.value.first() !is IDefaultSmlTransaction<*> }){
//                return
//            }
//
//            this.records = this.records.entries
//                .sortedBy {( it.value.first() as IDefaultSmlTransaction<*>).time ?: Instant.MIN }
//                .associate { it.key to it.value }.toMutableMap()
//        }
//
//        private fun removeEmptyGroups(records: MutableMap<String, MutableList<ISmlTransaction<*>>>){
//            for (entry in records.toMap().entries) {
//                if(entry.value.isEmpty()){
//                    records.remove(entry.key)
//                }
//            }
//        }
//
//        private fun executeFilter(records: MutableMap<String, MutableList<ISmlTransaction<*>>>, filter: IFilter<ISmlTransaction<*>>) {
//            for (entry in records.entries) {
//                records[entry.key] = entry.value.filter { filter.filter(it) }.toMutableList()
//            }
//            removeEmptyGroups(records)
//        }
//
//
//        fun filter(filter: IFilter<ISmlTransaction<*>>) : ExecutionPipelineBuilder = apply  {
//            executeFilter(this.records, filter)
//
//        }
//
//        fun <T : ISmlTransaction<*>> filterT(filter: IFilter<T>) : ExecutionPipelineBuilder = apply  {
//            executeFilter(this.records, filter as IFilter<ISmlTransaction<*>>)
//        }
//
//
//        fun resetStartNumber() = apply{
//            this.startNumber = 1;
//        }
//
//        fun filterByTime(fromInclusive: Instant = Instant.MIN, toInclusive: Instant = Instant.MAX) = apply {
//                records.filter { it.value
//                    .removeIf { it-> it !is IDefaultSmlTransaction<*>
//                            || it.time == null
//                            || it.time!!.isBefore(fromInclusive)
//                            || it.time!!.isAfter(toInclusive)
//                    }
//                }
//                removeEmptyGroups(records)
//        }
//
//        fun filterByTime(fromInclusive: Instant = Instant.MIN, toInclusive: Instant = Instant.MAX, timeExtractor: (ISmlTransaction<*>) -> Instant?) = apply{
//                records.filter {
//                    it.value
//                        .removeIf { it ->
//                                val time = timeExtractor(it)
//                                time == null
//                                    || time.isBefore(fromInclusive)
//                                    || time.isAfter(toInclusive)
//                        }
//                }
//                removeEmptyGroups(records)
//        }
//
//        fun filterByNumber(fromInclusive: Int = -1, toInclusive: Int = Integer.MAX_VALUE) = apply {
//                var i = 1;
//                for (group in records.toMap().keys) {
//                    records[group]?.removeIf {
//                        i++ !in fromInclusive .. toInclusive
//                    }
//                }
//
//                this.startNumber = max(fromInclusive, 1)
//                removeEmptyGroups(records)
//        }
//
//
//
//        fun <T : ISmlTransaction<*>> map(transform: (ISmlTransaction<*>) -> T) : ExecutionPipelineBuilder = apply  {
//            for (entry in records.entries) {
//                records[entry.key] = entry.value.map { transform.invoke(it) }
//                    .toMutableList() as MutableList<ISmlTransaction<*>>
//            }
//        }
//
//        fun addRecords(records: List<ISmlTransaction<*>>, group: String = "") : ExecutionPipelineBuilder = apply  {
//              this.records.getOrPut(group) {  mutableListOf() }.addAll(records)
//            // sort records?
//            sortGroups()
//        }
//
//        fun loadFiles(files: List<File>, formatter: DateTimeFormatter = context.dataFormatter) : ExecutionPipelineBuilder = apply   {
//            val souces = files.map {  DataSource.of(it) }
//
//            try {
//                    val readRecords = StreamReaderUtils.readAllToMap(Input(context.fileParser, souces )){
//                        val transaction = (it.content as IDefaultSmlTransaction<*>)
//                        transaction.time = transaction.time ?: TSUtil.parseTs(transaction.dateTime, formatter, ZoneId.systemDefault())
//                        transaction as ISmlTransaction<*>
//                    }
//                    .mapValues { it.value.toMutableList() }
//                    .filterValues { it.isNotEmpty() }
//                    println("Read ${readRecords.entries.sumOf { it.value.size }} records!")
//
//                    records.putAll(readRecords)
//
//                }catch (_: ClassCastException){
//                    val readRecords = StreamReaderUtils.readAllToMap(Input(context.fileParser, souces ))
//                        .mapKeys { File(it.key).absolutePath }
//                        .mapValues { it.value.toMutableList() }
//
//                    this.records.putAll(readRecords)
//                }
//
//            sortGroups()
//
//        }
//
//
//        private fun setPretty(pretty: Boolean) = apply {
//            var joiner = context.defaultJoiner
//            if(joiner is SmlTransactionsStringifier){
//                joiner.printContentPretty(pretty)
//            }
//        }
//
//        fun createLogsSummary( stringifier: IListStringifier<ISmlTransaction<*>> = context.defaultJoiner, pretty: Boolean? = null,) : ExecutionPipelineBuilder = apply {
//            require(records.isNotEmpty()) { "Cannot Write Logs Summary, please write logs file first!" }
//            if(pretty != null) {
//                setPretty(pretty)
//            }
//            logger.info("Creating logs summary!")
//            val writer = GrouppedListJoiner<ISmlTransaction<*>>(stringifier)
//            writer.setStartNumber(startNumber)
//            summary = writer.joing(records)
//        }
//
//        fun writeLogsSummaryTo(
//            file: File = File("out\\logs\\logs.txt"),
//        ) : ExecutionPipelineBuilder = apply {
//            require(summary != null) { "Cannot Write Logs Summary, please write logs file first!" }
//            logger.info("Write logs summary to ${file.absolutePath}")
//            file.createNewFileIfNotExists()
//            file.writeText(summary!!)
//        }
//
//
//        fun createScenario(
//            scenarioName: String = "Test",
//            from: Instant = Instant.MIN,
//            to: Instant = Instant.MAX,
//            builder: ScenarioBuilder.TimedScenarioBuilder.() -> Unit = {}
//        ) : ExecutionPipelineBuilder = apply {
//            require(records.isNotEmpty()) { "Cannot Write Logs Summary, please write logs file first!" }
//            logger.info("Create scenario $scenarioName")
//
//            val fabric = JTesterScenarioFabric
//            val recordsMap =
//                records.map { it.value }.flatten()
//                    .mapIndexed { index, it -> (index + 1) to it }
//                    .associate { it }
//
//            scenario = fabric.createScenario(
//                transactionsMap = recordsMap as NumberedMap<IDefaultSmlTransaction<out ISmlElement>>,
//                scenarioName,
//                from,
//                to,
//                context.scenarioNameSetter
//            ) {
//                builder()
//            }
//        }
//
//
//        private fun File.copyName(): File {
//            return if (this.parentFile.exists()) {
//                File(this.parentFile, this.nameWithoutExtension + "-copy" + this.extension)
//            } else {
//                File(this.nameWithoutExtension + "-copy" + this.extension)
//            }
//        }
//
//        fun writeScenarioToFile(
//            folder: File,
//            eventsFileName: String = "events.txt",
//            scenarioFileName: String = "scenario.txt"
//        ) : ExecutionPipelineBuilder = apply {
//            requireNotNull(scenario) { "Cannot write scenario, please create scenario first" }
//            logger.info("Write scenario to the folder ${folder.absolutePath}")
//            scenario!!.writeToFile(folder.absolutePath, scenarioFileName, eventsFileName)
//        }
//
//        fun applyScenarioToJtester(
//            inJtesterFile: File,
//            outJtesterFile: File = inJtesterFile.copyName()
//        ) : ExecutionPipelineBuilder = apply {
//            requireNotNull(scenario) { "Cannot write scenario, please create scenario first" }
//            logger.info("Apply scenario from ${inJtesterFile.absolutePath} to ${outJtesterFile.absolutePath}")
//            scenario!!.apply(inJtesterFile, outJtesterFile, true, true)
//        }
//
//        fun applyScenarioToJtester(
//            inJtesterFile: File,
//            createCopyOfSource: Boolean = true,
//            overwrite: Boolean = true
//        ) : ExecutionPipelineBuilder = apply {
//            requireNotNull(scenario) { "Cannot write scenario, please create scenario first" }
//            logger.info("Apply scenario to ${inJtesterFile.absolutePath}")
//            scenario!!.apply(inJtesterFile, overwrite, createCopyOfSource)
//
//        }
//
//        fun applyScenarioToJtester(jtesterXscData: XscData, outJtesterFile: File) : ExecutionPipelineBuilder = apply {
//            requireNotNull(scenario) { "Cannot write scenario, please create scenario first" }
//            logger.info("Apply scenario to ${outJtesterFile.absolutePath}")
//            val data = jtesterXscData.clone()
//            JTesterTools.applyScenarios(data, scenario!!)
//            JTesterTools.writeConfig(data, outJtesterFile, true, true)
//        }
//
//        fun result(): Output {
//            return  Output(records, summary, scenario)
//        }
//
//        fun resultAction(action : (Output) -> Unit ) = apply{
//            result().apply(action)
//        }
//
//    }
//
//
//}
//
//
//
//
