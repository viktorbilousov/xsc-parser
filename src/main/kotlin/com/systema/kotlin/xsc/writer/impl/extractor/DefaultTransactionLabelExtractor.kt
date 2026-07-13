package com.systema.kotlin.xsc.writer.impl.extractor


import com.systema.kotlin.xsc.tools.vfieName
import com.systema.kotlin.xsc.writer.TransactionJoinerBuilder
import org.vib.secs.sxfx.S2F41RemoteCommandSml
import org.vib.secs.sxfx.S6F11EventReportSml
import org.vib.sml.transaction.ISmlTransaction
import org.vib.sml.transaction.SxFx


open class DefaultTransactionLabelExtractor : SingleFieldExtractor(TransactionJoinerBuilder.COLUMN_LABEL) {


    private inline fun <T, reified R> T.transformIfNotInstanceOf(transform: (T) -> R): R {
        return if(this is R) this
        else transform(this)
    }

    override fun extractField(transaction: ISmlTransaction<*>): String? {
         return when (transaction.sxfx) {
             SxFx(6,11, true) -> {
                 val content = (transaction.content as? S6F11EventReportSml) ?: S6F11EventReportSml.of(transaction.content.asSmlList)
                 val ceid = content.ceid
                 "[$ceid]"
             }
             SxFx(2,41, true) -> {
                 val content = transaction.content
                 try {
                     val rcmd = content.transformIfNotInstanceOf { S2F41RemoteCommandSml.of(it.asSmlList) }
                     "[RCMD: " + (rcmd.vfieName ?: rcmd.rcmdName) + "]"
                 }catch (e: Exception){
                     throw IllegalStateException("Cannot parse rcmd to RemoteCommand: $transaction", e)
                 }

             }
             else -> {
                 null
             }
         }
    }

}
