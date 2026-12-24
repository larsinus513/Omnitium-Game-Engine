# Omnitium Game Engine

Multi-module Kotlin game engine built with **Maven** (`https://maven.google.com` + Maven Central), **libGDX** (`1.13.1`), and **Filament** (`1.82.0`) targeting **Windows** and **Android**, complete with a built-in **Omnitium IDE** and `.omni` script syntax.

## Modules
- `core`: Fixed-timestep simulation loop (`FixedStepLoop`), `World`, `Transform`, `Velocity`, `GameEntity`, `InputState`, `RendererBridge`, `OmnitiumScript`, and `OmnitiumGame`.
- `ide`: Desktop scene/script editor (`com.omnitium.ide.IdeMainKt`) with Run, Step 1 Frame, Pause/Resume, Save, live entity inspector, and script console.
- `windows`: LWJGL3 desktop launcher (`com.omnitium.windows.WindowsLauncherKt`), supporting `--ide` to launch the IDE directly.
- `android`: Android launcher (`AndroidLauncher`) + `FilamentRendererBridge` using `SurfaceView`, `UiHelper`, `SwapChain`, and `TransformManager`.

## Omnitium Script Syntax (`.omni`)
Lines starting with `#` or `//` are comments; blank lines are ignored.

| Command | Syntax | Example | Description |
| --- | --- | --- | --- |
| `spawn` | `spawn <Name> [x y z]` | `spawn Player 0 1 0` | Creates a named entity at `(x, y, z)`. |
| `pos` | `pos <Name> <x> <y> <z>` | `pos Player 2 0 -3` | Sets world position of `<Name>`. |
| `rot` | `rot <Name> <rx> <ry> <rz>` | `rot Player 0 90 0` | Sets Euler rotation angles in degrees. |
| `scale` | `scale <Name> <sx> <sy> <sz>` | `scale Player 1 2 1` | Sets scale along X, Y, and Z. |
| `vel` | `vel <Name> <vx> <vy> <vz>` | `vel Drone 0 1 0` | Sets linear velocity in units per second. |
| `spin` | `spin <Name> <degPerSecY>` | `spin Player 45` | Continuously rotates `<Name>` around Y each fixed step. |
| `mesh` | `mesh <Name> <assetPath>` | `mesh Drone assets/drone.glb` | Assigns a mesh asset path and registers it in `World.assets`. |
| `asset` | `asset <Key> <assetPath>` | `asset skybox assets/sky.ktx` | Registers a named asset path in `World.assets`. |
| `log` | `log <message>` | `log Scene ready` | Appends a log line to the script output. |
