package com.hybrid.app

import android.os.Bundle
import com.getcapacitor.BridgeActivity
import com.hybrid.app.plugins.AnalyseRequestPlugin
import com.hybrid.app.plugins.AnalysisProfilePlugin
import com.hybrid.app.plugins.AnalysisServicePlugin
import com.hybrid.app.plugins.AnalysisSpecificationPlugin
import com.hybrid.app.plugins.AuthPlugin
import com.hybrid.app.plugins.ClientPlugin
import com.hybrid.app.plugins.ContactPlugin
import com.hybrid.app.plugins.LabContactPlugin
import com.hybrid.app.plugins.SampleConditionPlugin
import com.hybrid.app.plugins.SampleContainerPlugin
import com.hybrid.app.plugins.SamplePointPlugin
import com.hybrid.app.plugins.SamplePreservationPlugin
import com.hybrid.app.plugins.SampleTypePlugin
import com.hybrid.app.plugins.SamplingDeviationPlugin
import com.hybrid.app.plugins.StorageLocationPlugin

class MainActivity: BridgeActivity(){
    override fun onCreate(savedInstanceState: Bundle?) {
        registerPlugin(AnalyseRequestPlugin::class.java)
        registerPlugin(AnalysisProfilePlugin::class.java)
        registerPlugin(AnalysisServicePlugin::class.java)
        registerPlugin(AnalysisSpecificationPlugin::class.java)
        registerPlugin(AuthPlugin::class.java)
        registerPlugin(ClientPlugin::class.java)
        registerPlugin(ContactPlugin::class.java)
        registerPlugin(LabContactPlugin::class.java)
        registerPlugin(SampleConditionPlugin::class.java)
        registerPlugin(SampleContainerPlugin::class.java)
        registerPlugin(SamplePointPlugin::class.java)
        registerPlugin(SamplePreservationPlugin::class.java)
        registerPlugin(SampleTypePlugin::class.java)
        registerPlugin(SamplingDeviationPlugin::class.java)
        registerPlugin(StorageLocationPlugin::class.java)
        super.onCreate(savedInstanceState)
    }
}
