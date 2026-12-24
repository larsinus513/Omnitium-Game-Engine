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

data class Velocity(
    var vx: Float = 0f,
    var vy: Float = 0f,
    var vz: Float = 0f,
    var spinYPerSec: Float = 0f
)

data class GameEntity(
    val id: Long,
    val name: String,
    val transform: Transform = Transform(),
    val velocity: Velocity = Velocity(),
    var meshAsset: String? = null,
    var active: Boolean = true
)

data class InputState(
    var moveX: Float = 0f,
    var moveZ: Float = 0f,
    var pointerDown: Boolean = false,
    var pointerX: Float = 0f,
    var pointerY: Float = 0f
)

class World {
    private var nextId = 1L
    val entities = linkedMapOf<String, GameEntity>()
    val assets = linkedMapOf<String, String>()

    fun spawn(name: String, x: Float = 0f, y: Float = 0f, z: Float = 0f): GameEntity {
        val entity = GameEntity(
            id = nextId++,
            name = name,
            transform = Transform(posX = x, posY = y, posZ = z)
        )
        entities[name] = entity
        return entity
    }

    fun getOrCreate(name: String): GameEntity =
        entities.getOrPut(name) { spawn(name) }

    fun clear() {
        entities.clear()
        nextId = 1L
    }

    fun stepPhysics(dt: Float) {
        for (e in entities.values) {
            if (!e.active) continue
            e.transform.posX += e.velocity.vx * dt
            e.transform.posY += e.velocity.vy * dt
            e.transform.posZ += e.velocity.vz * dt
            if (e.velocity.spinYPerSec != 0f) {
                e.transform.rotY = (e.transform.rotY + e.velocity.spinYPerSec * dt) % 360f
            }
        }
    }
}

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
