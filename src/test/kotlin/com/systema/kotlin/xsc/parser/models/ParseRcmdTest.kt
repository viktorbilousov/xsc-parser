package com.systema.kotlin.xsc.parser.models

import com.systema.kotlin.xsc.model.sml.RemoteCommand
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.vib.logs.model.DataSource
import org.vib.sml.SmlType
import org.vib.parser.sml.reader.SmlParser

class ParseRcmdTest {

    val rcmd=  """HCS: S2F41 W  * Host command send
<L[2] L2a  
  <A[6] RCMD { VfeiName="LOAD_LP" SxFy="S2F41" } 'LoadLP'> * Remote command code
  <L[2] remoteCommandLists  
    <L[2] RemoteCommandList  
      <A[14] CPNAME { VfeiName="PORT_ID" } 'LoadportNumber'> * Command parameter name
      <U4[1] CPVAL { SecsType="U4" } 0> * Command parameter value
    >
    <L[2] RemoteCommandList  
      <A[21] CPNAME { VfeiName="MATERIAL_SPECIFICATION" } 'MaterialSpecification'> * Command parameter name
      <A[17] CPVAL { SecsType="A" } 'Cassette 150mm LT'> * Command parameter value
    >
  >
>
."""

    val rcmdEmptyList=  """HCS: S2F41 W  * Host command send
<L[2] L2a  
  <A[6] RCMD { VfeiName="LOAD_LP" SxFy="S2F41" } 'LoadLP'> * Remote command code
  <L[0] remoteCommandLists  
  >
>
."""

    val rcmdEmptyList2=  """HCS: S2F41 W  * Host command send
<L[2] L2a  
  <A[6] RCMD { VfeiName="LOAD_LP" SxFy="S2F41" } 'LoadLP'> * Remote command code
>
."""

    @Test
    fun `should parse rcmd`() {
        val obj = SmlParser.Companion.instance.parseNext(DataSource.Companion.of(rcmd))!!.asSmlList
        val rcmd = RemoteCommand.Companion.of(obj.asSmlList)

        rcmd.rcmdName shouldBe "LoadLP"
        rcmd.rdmdVfeiName shouldBe "LOAD_LP"

        rcmd.parameters.size shouldBe 2

        val p1 = rcmd.parameters[0]
        val p2 = rcmd.parameters[1]

        p1.name shouldBe "LoadportNumber"
        p1.vfeiName shouldBe "PORT_ID"
        p1.value shouldBe 0
        p1.type shouldBe SmlType.Companion.U4

        p2.name shouldBe "MaterialSpecification"
        p2.vfeiName shouldBe "MATERIAL_SPECIFICATION"
        p2.value shouldBe "Cassette 150mm LT"
        p2.type shouldBe SmlType.Companion.A


        val remoteCmdList = rcmd.remoteCommandLists
        remoteCmdList.size shouldBe 2
        val r1 = remoteCmdList[0]
        val r2 = remoteCmdList[1]

        r1.cpname shouldBe "LoadportNumber"
        r1.vfieName shouldBe "PORT_ID"
        r1.cpval shouldBe 0
        r1.secsType shouldBe SmlType.Companion.L

        r2.cpname shouldBe "MaterialSpecification"
        r2.vfieName shouldBe "MATERIAL_SPECIFICATION"
        r2.cpval shouldBe "Cassette 150mm LT"
        r2.secsType shouldBe SmlType.Companion.L

    }

    @Test
    fun `empty parameter list is parsed`() {
        val list = SmlParser.instance.parseNext(DataSource.of(rcmdEmptyList))!!.asSmlList
        list.size shouldBe 2
        list.getAsList(1).size shouldBe 0
        val command = RemoteCommand.of(list)
        command.rcmdName shouldBe "LoadLP"
        command.rdmdVfeiName shouldBe "LOAD_LP"
        command.parameters.size shouldBe 0
        command.remoteCommandLists.size shouldBe 0
    }

    @Test
    fun `missing parameter list is rejected by remote command model`() {
        val list = SmlParser.instance.parseNext(DataSource.of(rcmdEmptyList2))!!.asSmlList
        list.size shouldBe 1
        assertThrows<IndexOutOfBoundsException> { RemoteCommand.of(list) }
    }

}