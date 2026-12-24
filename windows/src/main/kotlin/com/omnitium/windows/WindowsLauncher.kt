package com.omnitium.windows

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration
import com.omnitium.engine.OmnitiumGame

fun main() {
    val config = Lwjgl3ApplicationConfiguration().apply {
        setTitle("Omnitium Game Engine (Windows)")
        setWindowedMode(1280, 720)
    }
    Lwjgl3Application(OmnitiumGame(), config)
}
