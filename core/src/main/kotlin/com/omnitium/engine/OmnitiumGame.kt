package com.omnitium.engine

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.GL20

class OmnitiumGame(
    private val rendererBridge: RendererBridge? = null,
    private val initialScript: String? = null
) : ApplicationAdapter() {

    val entitiesByName = linkedMapOf<String, GameEntity>()
    private lateinit var loop: FixedStepLoop

    override fun create() {
        entitiesByName["Player"] = GameEntity(id = 1L, name = "Player", spinYPerSec = 45f)
        if (!initialScript.isNullOrBlank()) {
            OmnitiumScript.execute(initialScript, entitiesByName)
        }
        rendererBridge?.init()
        loop = FixedStepLoop(
            onFixedUpdate = { dt ->
                entitiesByName.values.forEach { entity ->
                    if (entity.spinYPerSec != 0f) {
                        entity.transform.rotY += entity.spinYPerSec * dt
                    }
                }
            },
            onFrame = { frameDt ->
                rendererBridge?.syncEntities(entitiesByName.values)
                rendererBridge?.renderFrame(frameDt)
            }
        )
    }

    override fun render() {
        Gdx.gl.glClearColor(0.06f, 0.08f, 0.12f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        if (::loop.isInitialized) {
            loop.tick(Gdx.graphics.deltaTime)
        }
    }

    override fun dispose() {
        rendererBridge?.dispose()
    }
}
