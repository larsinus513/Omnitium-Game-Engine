package com.omnitium.android

import com.google.android.filament.Camera
import com.google.android.filament.Engine
import com.google.android.filament.EntityManager
import com.google.android.filament.Renderer
import com.google.android.filament.Scene
import com.google.android.filament.View
import com.omnitium.engine.GameEntity
import com.omnitium.engine.RendererBridge

class FilamentRendererBridge : RendererBridge {
    private var engine: Engine? = null
    private var renderer: Renderer? = null
    private var scene: Scene? = null
    private var view: View? = null
    private var camera: Camera? = null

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
    }

    override fun syncEntities(entities: Collection<GameEntity>) {
        // Hook TransformManager updates here once Filament mesh entities are spawned
    }

    override fun renderFrame(deltaSeconds: Float) {
        // SwapChain rendering attaches to an Android SurfaceView/TextureView swapChain
    }

    override fun dispose() {
        view?.let { engine?.destroyView(it) }
        scene?.let { engine?.destroyScene(it) }
        renderer?.let { engine?.destroyRenderer(it) }
        camera?.let { engine?.destroyCameraComponent(it.entity) }
        engine?.destroy()
        engine = null
        renderer = null
        scene = null
        view = null
        camera = null
    }
}
