package com.omnitium.android

import android.view.Surface
import android.view.SurfaceView
import com.google.android.filament.Camera
import com.google.android.filament.Engine
import com.google.android.filament.EntityManager
import com.google.android.filament.Renderer
import com.google.android.filament.Scene
import com.google.android.filament.SwapChain
import com.google.android.filament.View
import com.google.android.filament.android.UiHelper
import com.omnitium.engine.GameEntity
import com.omnitium.engine.RendererBridge

class FilamentRendererBridge(
    private val surfaceView: SurfaceView
) : RendererBridge, UiHelper.RendererCallback {

    private var engine: Engine? = null
    private var renderer: Renderer? = null
    private var scene: Scene? = null
    private var view: View? = null
    private var camera: Camera? = null
    private var swapChain: SwapChain? = null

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
        view?.setViewport(com.google.android.filament.Viewport(0, 0, width, safeHeight))
        val aspect = width.toDouble() / safeHeight.toDouble()
        camera?.setProjection(45.0, aspect, 0.1, 100.0, Camera.Fov.VERTICAL)
    }

    override fun syncEntities(entities: Collection<GameEntity>) {
        // Sync entity transforms into Filament TransformManager when renderable entities are added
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
