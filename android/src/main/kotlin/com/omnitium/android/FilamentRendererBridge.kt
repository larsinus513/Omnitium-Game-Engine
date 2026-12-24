package com.omnitium.android

import android.view.Surface
import android.view.SurfaceView
import com.google.android.filament.Camera
import com.google.android.filament.Engine
import com.google.android.filament.EntityManager
import com.google.android.filament.Renderer
import com.google.android.filament.Scene
import com.google.android.filament.SwapChain
import com.google.android.filament.TransformManager
import com.google.android.filament.View
import com.google.android.filament.Viewport
import com.google.android.filament.android.UiHelper
import com.omnitium.engine.GameEntity
import com.omnitium.engine.RendererBridge
import kotlin.math.cos
import kotlin.math.sin

class FilamentRendererBridge(
    private val surfaceView: SurfaceView
) : RendererBridge, UiHelper.RendererCallback {

    private var engine: Engine? = null
    private var renderer: Renderer? = null
    private var scene: Scene? = null
    private var view: View? = null
    private var camera: Camera? = null
    private var swapChain: SwapChain? = null
    private val entityHandles = mutableMapOf<Long, Int>()
    private val transformMatrix = FloatArray(16)

    private val uiHelper = UiHelper(UiHelper.ContextErrorPolicy.DONT_CHECK).apply {
        renderCallback = this@FilamentRendererBridge
    }

    override fun init() {
        val createdEngine = Engine.create()
        val createdRenderer = createdEngine.createRenderer()
        val createdScene = createdEngine.createScene()
        val createdView = createdEngine.createView().apply {
            scene = createdScene
        }
        val cameraEntity = EntityManager.get().create()
        val createdCamera = createdEngine.createCamera(cameraEntity).apply {
            setProjection(45.0, 16.0 / 9.0, 0.1, 100.0, Camera.Fov.VERTICAL)
            lookAt(0.0, 2.0, 6.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0)
        }
        createdView.camera = createdCamera

        engine = createdEngine
        renderer = createdRenderer
        scene = createdScene
        view = createdView
        camera = createdCamera

        uiHelper.attachTo(surfaceView)
    }

    override fun onNativeWindowChanged(surface: Surface) {
        val activeEngine = engine ?: return
        swapChain?.let { activeEngine.destroySwapChain(it) }
        swapChain = activeEngine.createSwapChain(surface)
    }

    override fun onDetachedFromSurface() {
        val activeEngine = engine
        swapChain?.let { activeEngine?.destroySwapChain(it) }
        swapChain = null
    }

    override fun onResized(width: Int, height: Int) {
        val safeHeight = height.coerceAtLeast(1)
        view?.viewport = Viewport(0, 0, width, safeHeight)
        val aspect = width.toDouble() / safeHeight.toDouble()
        camera?.setProjection(45.0, aspect, 0.1, 100.0, Camera.Fov.VERTICAL)
    }

    override fun syncEntities(entities: Collection<GameEntity>) {
        val activeEngine = engine ?: return
        val tm: TransformManager = activeEngine.transformManager
        for (entity in entities) {
            val handle = entityHandles.getOrPut(entity.id) {
                val e = EntityManager.get().create()
                tm.create(e)
                scene?.addEntity(e)
                e
            }
            val inst = tm.getInstance(handle)
            if (inst != 0) {
                buildModelMatrix(entity, transformMatrix)
                tm.setTransform(inst, transformMatrix)
            }
        }
    }

    private fun buildModelMatrix(entity: GameEntity, out: FloatArray) {
        val t = entity.transform
        val rx = Math.toRadians(t.rotX.toDouble()).toFloat()
        val ry = Math.toRadians(t.rotY.toDouble()).toFloat()
        val rz = Math.toRadians(t.rotZ.toDouble()).toFloat()
        val cx = cos(rx)
        val sx = sin(rx)
        val cy = cos(ry)
        val sy = sin(ry)
        val cz = cos(rz)
        val sz = sin(rz)

        out[0] = (cy * cz) * t.scaleX
        out[1] = (cy * sz) * t.scaleX
        out[2] = (-sy) * t.scaleX
        out[3] = 0f

        out[4] = (sx * sy * cz - cx * sz) * t.scaleY
        out[5] = (sx * sy * sz + cx * cz) * t.scaleY
        out[6] = (sx * cy) * t.scaleY
        out[7] = 0f

        out[8] = (cx * sy * cz + sx * sz) * t.scaleZ
        out[9] = (cx * sy * sz - sx * cz) * t.scaleZ
        out[10] = (cx * cy) * t.scaleZ
        out[11] = 0f

        out[12] = t.posX
        out[13] = t.posY
        out[14] = t.posZ
        out[15] = 1f
    }

    override fun renderFrame(deltaSeconds: Float) {
        if (!uiHelper.isReadyToRender()) return
        val activeRenderer = renderer ?: return
        val activeSwapChain = swapChain ?: return
        val activeView = view ?: return

        if (activeRenderer.beginFrame(activeSwapChain, System.nanoTime())) {
            activeRenderer.render(activeView)
            activeRenderer.endFrame()
        }
    }

    override fun dispose() {
        uiHelper.detach()
        val activeEngine = engine
        for (handle in entityHandles.values) {
            scene?.remove(handle)
            activeEngine?.destroyEntity(handle)
            EntityManager.get().destroy(handle)
        }
        entityHandles.clear()
        swapChain?.let { activeEngine?.destroySwapChain(it) }
        swapChain = null
        view?.let { activeEngine?.destroyView(it) }
        scene?.let { activeEngine?.destroyScene(it) }
        renderer?.let { activeEngine?.destroyRenderer(it) }
        camera?.let { activeEngine?.destroyCameraComponent(it.entity) }
        activeEngine?.destroy()
        engine = null
        renderer = null
        scene = null
        view = null
        camera = null
    }
}
