package com.omnitium.engine

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.GL20

class OmnitiumGame(
    private val rendererBridge: RendererBridge? = null
) : ApplicationAdapter() {

    private val entities = mutableListOf<GameEntity>()
    private lateinit var loop: FixedStepLoop

    override fun create() {
        entities.add(GameEntity(id = 1L, name = "Player"))
        rendererBridge?.init()
        loop = FixedStepLoop(
            onFixedUpdate = { dt ->
                entities.firstOrNull()?.let { player ->
                    player.transform.rotY += 45f * dt
                }
            },
            onFrame = { frameDt ->
                rendererBridge?.syncEntities(entities)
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
