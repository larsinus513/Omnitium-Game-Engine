package com.omnitium.engine

data class Transform(
    var posX: Float = 0f,
    var posY: Float = 0f,
    var posZ: Float = 0f,
    var rotX: Float = 0f,
    var rotY: Float = 0f,
    var rotZ: Float = 0f,
    var scaleX: Float = 1f,
    var scaleY: Float = 1f,
    var scaleZ: Float = 1f
)

data class GameEntity(
    val id: Long,
    val name: String,
    val transform: Transform = Transform(),
    var spinYPerSec: Float = 0f
)

interface RendererBridge {
    fun init()
    fun syncEntities(entities: Collection<GameEntity>)
    fun renderFrame(deltaSeconds: Float)
    fun dispose()
}

class FixedStepLoop(
    private val fixedDt: Float = 1f / 60f,
    private val onFixedUpdate: (Float) -> Unit,
    private val onFrame: (Float) -> Unit
) {
    private var accumulator = 0f

    fun tick(rawDeltaSeconds: Float) {
        val dt = rawDeltaSeconds.coerceAtMost(0.25f)
        accumulator += dt
        while (accumulator >= fixedDt) {
            onFixedUpdate(fixedDt)
            accumulator -= fixedDt
        }
        onFrame(dt)
    }
}
