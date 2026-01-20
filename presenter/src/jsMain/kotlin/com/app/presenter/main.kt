package com.app.presenter

import app.cash.zipline.Zipline
import com.app.schema.TravelWidget
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

fun main(){
   // println("Travel Widget Service Loaded")
}

private val zipline by lazy { Zipline.get() }


@OptIn(ExperimentalJsExport::class)
@JsExport
fun launch() {
    val zipline = Zipline.get()
    zipline.bind<TravelWidget>("TravelWidgetService", TravelWidgetService())
    //println("TravelWidgetService bound to Zipline")
}