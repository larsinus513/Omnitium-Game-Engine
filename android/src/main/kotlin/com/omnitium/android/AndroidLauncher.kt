package com.omnitium.android

import android.os.Bundle
import android.view.SurfaceView
import android.view.ViewGroup
import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.google.android.filament.Filament
import com.omnitium.engine.OmnitiumGame

class AndroidLauncher : AndroidApplication() {

    private lateinit var surfaceView: SurfaceView
    private lateinit var filamentBridge: FilamentRendererBridge

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Filament.init()

        surfaceView = SurfaceView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        setContentView(surfaceView)

        filamentBridge = FilamentRendererBridge(surfaceView)

        val config = AndroidApplicationConfiguration()
        initialize(OmnitiumGame(rendererBridge = filamentBridge), config)
    }
}
