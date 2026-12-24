package com.omnitium.windows

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration
import com.omnitium.engine.OmnitiumGame
import com.omnitium.ide.main as launchIde
import java.io.File

fun main(args: Array<String>) {
    if (args.contains("--ide")) {
        launchIde(args)
        return
    }
    val scriptFile = File("scripts/demo.omni")
    val scriptText = if (scriptFile.exists()) scriptFile.readText() else null
    val config = Lwjgl3ApplicationConfiguration().apply {
        setTitle("Omnitium Game Engine (Windows)")
        setWindowedMode(1280, 720)
    }
    Lwjgl3Application(OmnitiumGame(initialScript = scriptText), config)
}
