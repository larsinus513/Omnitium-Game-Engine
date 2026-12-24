package com.omnitium.android

import android.os.Bundle
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.google.android.filament.Filament
import com.omnitium.engine.OmnitiumGame

class AndroidLauncher : AndroidApplication() {
    private val filamentBridge = FilamentRendererBridge()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Filament.init()
        val config = AndroidApplicationConfiguration()
        initialize(OmnitiumGame(rendererBridge = filamentBridge), config)
    }
}
