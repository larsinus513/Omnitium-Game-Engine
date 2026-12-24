package com.omnitium.engine

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.graphics.GL20

class OmnitiumGame(
    private val rendererBridge: RendererBridge? = null,
    private val initialScript: String? = null
) : ApplicationAdapter() {

    val world = World()
    val input = InputState()
    private lateinit var loop: FixedStepLoop

    override fun create() {
        world.spawn("Player", 0f, 0f, 0f).apply {
            velocity.spinYPerSec = 45f
        }
        if (!initialScript.isNullOrBlank()) {
            OmnitiumScript.execute(initialScript, world)
        }
        rendererBridge?.init()
        loop = FixedStepLoop(
            onFixedUpdate = { dt ->
                pollInput()
                world.entities["Player"]?.let { player ->
                    val speed = 4f
                    player.transform.posX += input.moveX * speed * dt
                    player.transform.posZ += input.moveZ * speed * dt
                }
                world.stepPhysics(dt)
            },
            onFrame = { frameDt ->
                rendererBridge?.syncEntities(world.entities.values)
                rendererBridge?.renderFrame(frameDt)
            }
        )
    }

    private fun pollInput() {
        val gdxInput = Gdx.input ?: return
        var mx = 0f
        var mz = 0f
        if (gdxInput.isKeyPressed(Input.Keys.A) || gdxInput.isKeyPressed(Input.Keys.LEFT)) mx -= 1f
        if (gdxInput.isKeyPressed(Input.Keys.D) || gdxInput.isKeyPressed(Input.Keys.RIGHT)) mx += 1f
        if (gdxInput.isKeyPressed(Input.Keys.W) || gdxInput.isKeyPressed(Input.Keys.UP)) mz -= 1f
        if (gdxInput.isKeyPressed(Input.Keys.S) || gdxInput.isKeyPressed(Input.Keys.DOWN)) mz += 1f
        input.moveX = mx
        input.moveZ = mz
        input.pointerDown = gdxInput.isTouched
        input.pointerX = gdxInput.x.toFloat()
        input.pointerY = gdxInput.y.toFloat()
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
