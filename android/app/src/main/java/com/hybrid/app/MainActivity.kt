package com.hybrid.app

import android.os.Bundle
import com.getcapacitor.BridgeActivity
import com.hybrid.app.plugins.AnalyseRequestPlugin
import com.hybrid.app.plugins.AuthPlugin

class MainActivity: BridgeActivity(){
    override fun onCreate(savedInstanceState: Bundle?) {
        registerPlugin(AnalyseRequestPlugin::class.java)
        registerPlugin(AuthPlugin::class.java)
        super.onCreate(savedInstanceState)
    }
}
