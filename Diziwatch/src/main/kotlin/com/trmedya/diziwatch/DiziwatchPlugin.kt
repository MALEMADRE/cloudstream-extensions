package com.trmedya.diziwatch

import android.content.Context
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin

@CloudstreamPlugin
class DiziwatchPlugin : Plugin() {
    override fun load(context: Context) {
        registerMainAPI(DiziwatchProvider())
    }
}
