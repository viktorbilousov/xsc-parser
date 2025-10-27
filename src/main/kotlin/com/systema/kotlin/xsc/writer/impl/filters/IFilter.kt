package com.systema.kotlin.xsc.writer.impl.filters

fun interface IFilter<T> {
    fun filter(obj: T) : Boolean
}