package com.omnitium.engine

/**
 * Executes Omnitium (.omni) scene/entity syntax against a mutable entity map.
 * Supported commands:
 *   spawn <Name> <x> <y> <z>
 *   pos <Name> <x> <y> <z>
 *   rot <Name> <rx> <ry> <rz>
 *   scale <Name> <sx> <sy> <sz>
 *   spin <Name> <degPerSecY>
 *   log <message>
 */
object OmnitiumScript {
    fun execute(
        script: String,
        entities: MutableMap<String, GameEntity>,
        logs: MutableList<String> = mutableListOf()
    ): List<String> {
        var nextId = (entities.values.maxOfOrNull { it.id } ?: 0L) + 1L
        script.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && !it.startsWith("//") }
            .forEach { line ->
                val parts = line.split(Regex("\\s+"))
                when (parts[0].lowercase()) {
                    "spawn" -> {
                        val name = parts.getOrElse(1) { "Entity_$nextId" }
                        val x = parts.getOrNull(2)?.toFloatOrNull() ?: 0f
                        val y = parts.getOrNull(3)?.toFloatOrNull() ?: 0f
                        val z = parts.getOrNull(4)?.toFloatOrNull() ?: 0f
                        val entity = GameEntity(
                            id = nextId++,
                            name = name,
                            transform = Transform(posX = x, posY = y, posZ = z)
                        )
                        entities[name] = entity
                        logs += "Spawned '$name' at ($x, $y, $z)"
                    }
                    "pos" -> {
                        val name = parts.getOrNull(1) ?: return@forEach
                        val e = entities.getOrPut(name) { GameEntity(nextId++, name) }
                        e.transform.posX = parts.getOrNull(2)?.toFloatOrNull() ?: e.transform.posX
                        e.transform.posY = parts.getOrNull(3)?.toFloatOrNull() ?: e.transform.posY
                        e.transform.posZ = parts.getOrNull(4)?.toFloatOrNull() ?: e.transform.posZ
                        logs += "Moved '$name' -> (${e.transform.posX}, ${e.transform.posY}, ${e.transform.posZ})"
                    }
                    "rot" -> {
                        val name = parts.getOrNull(1) ?: return@forEach
                        val e = entities.getOrPut(name) { GameEntity(nextId++, name) }
                        e.transform.rotX = parts.getOrNull(2)?.toFloatOrNull() ?: e.transform.rotX
                        e.transform.rotY = parts.getOrNull(3)?.toFloatOrNull() ?: e.transform.rotY
                        e.transform.rotZ = parts.getOrNull(4)?.toFloatOrNull() ?: e.transform.rotZ
                        logs += "Rotated '$name' -> (${e.transform.rotX}, ${e.transform.rotY}, ${e.transform.rotZ})"
                    }
                    "scale" -> {
                        val name = parts.getOrNull(1) ?: return@forEach
                        val e = entities.getOrPut(name) { GameEntity(nextId++, name) }
                        e.transform.scaleX = parts.getOrNull(2)?.toFloatOrNull() ?: e.transform.scaleX
                        e.transform.scaleY = parts.getOrNull(3)?.toFloatOrNull() ?: e.transform.scaleY
                        e.transform.scaleZ = parts.getOrNull(4)?.toFloatOrNull() ?: e.transform.scaleZ
                        logs += "Scaled '$name' -> (${e.transform.scaleX}, ${e.transform.scaleY}, ${e.transform.scaleZ})"
                    }
                    "spin" -> {
                        val name = parts.getOrNull(1) ?: return@forEach
                        val e = entities.getOrPut(name) { GameEntity(nextId++, name) }
                        e.spinYPerSec = parts.getOrNull(2)?.toFloatOrNull() ?: 45f
                        logs += "Set spin '$name' = ${e.spinYPerSec} deg/s"
                    }
                    "log" -> {
                        val msg = line.removePrefix(parts[0]).trim()
                        logs += "[SCRIPT] $msg"
                    }
                    else -> {
                        logs += "[WARN] Unknown command: $line"
                    }
                }
            }
        return logs
    }
}
