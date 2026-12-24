# Omnitium Game Engine

Multi-module Kotlin game engine built with **Maven** (Google Maven + Maven Central), **libGDX** (`1.13.1`), and **Filament** (`1.82.0`) targeting **Windows** and **Android**, complete with a built-in **Omnitium IDE** and `.omni` script syntax.

## Modules
- `core`: Fixed-timestep simulation loop (`FixedStepLoop`), `Transform`, `GameEntity`, `RendererBridge`, `OmnitiumScript`, and `OmnitiumGame`.
- `ide`: Desktop scene/script editor (`com.omnitium.ide.IdeMainKt`) with live entity inspector and script runner.
- `windows`: LWJGL3 desktop launcher (`com.omnitium.windows.WindowsLauncherKt`), supporting `--ide` to open the IDE directly.
- `android`: Android launcher (`AndroidLauncher`) + `FilamentRendererBridge` using `filament-android`, `filament-utils-android`, and `gltfio-android`.

## Omnitium Script Syntax (`.omni`)
Comments start with `#` or `//`. Blank lines are ignored.

| Command | Syntax | Example | Description |
| --- | --- | --- | --- |
| `spawn` | `spawn <Name> [x y z]` | `spawn Player 0 1 0` | Creates a named entity at `(x, y, z)` (defaults to `0 0 0`). |
| `pos` | `pos <Name> <x> <y> <z>` | `pos Player 2 0 -3` | Sets world position of `<Name>`. |
| `rot` | `rot <Name> <rx> <ry> <rz>` | `rot Player 0 90 0` | Sets Euler rotation angles in degrees. |
| `scale` | `scale <Name> <sx> <sy> <sz>` | `scale Player 1 2 1` | Sets scale factors along X, Y, and Z. |
| `spin` | `spin <Name> <degPerSecY>` | `spin Player 45` | Continuously rotates `<Name>` around Y each fixed step. |
| `log` | `log <message>` | `log Scene ready` | Prints a message to the IDE console / script log list. |

## Running Locally with Maven
- Compile all modules: `mvn -T 4 -U test-compile`
- Run IDE: `mvn -pl ide package && java -jar ide/target/ide-0.1.0-SNAPSHOT-shaded.jar`
- Run Windows game: `mvn -pl windows package && java -jar windows/target/windows-0.1.0-SNAPSHOT-shaded.jar`
