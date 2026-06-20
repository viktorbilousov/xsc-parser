package com.systema.kotlin.xsc.writer.impl.extractor


import org.vib.sml.transaction.ISmlTransaction
import org.vib.sml.transaction.SxFx
import com.systema.kotlin.xsc.model.sml.CollectionEvent
import com.systema.kotlin.xsc.model.sml.RemoteCommand
import com.systema.kotlin.xsc.writer.TransactionJoinerBuilder


open class DefaultTransactionLabelExtractor : SingleFieldExtractor(TransactionJoinerBuilder.COLUMN_LABEL) {


    private inline fun <T, reified R> T.transformIfNotInstanceOf(transform: (T) -> R): R {
        return if(this is R) this
        else transform(this)
    }

    override fun extractField(transaction: ISmlTransaction<*>): String? {
         return when (transaction.sxfx) {
             SxFx(6,11, true) -> {
                 val content = (transaction.content as? CollectionEvent) ?: CollectionEvent.of(transaction.content.asSmlList)
                 val ceid = content.ceid
                 "[$ceid]"
             }
             SxFx(2,41, true) -> {
                 val content = transaction.content
                 try {
                     val rcmd = content.transformIfNotInstanceOf { RemoteCommand.of(it.asSmlList) }
                     "[RCMD: " + (rcmd.rdmdVfeiName ?: rcmd.rcmdName) + "]"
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
