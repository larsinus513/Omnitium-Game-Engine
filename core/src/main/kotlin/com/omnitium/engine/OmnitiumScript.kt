package com.omnitium.engine

object OmnitiumScript {
    fun execute(
        script: String,
        world: World,
        logs: MutableList<String> = mutableListOf()
    ): List<String> {
        script.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && !it.startsWith("//") }
            .forEach { line ->
                val parts = line.split(Regex("\\s+"))
                when (parts[0].lowercase()) {
                    "spawn" -> {
                        val name = parts.getOrElse(1) { "Entity_${world.entities.size + 1}" }
                        val x = parts.getOrNull(2)?.toFloatOrNull() ?: 0f
                        val y = parts.getOrNull(3)?.toFloatOrNull() ?: 0f
                        val z = parts.getOrNull(4)?.toFloatOrNull() ?: 0f
                        world.spawn(name, x, y, z)
                        logs += "Spawned '$name' at ($x, $y, $z)"
                    }
                    "pos" -> {
                        val name = parts.getOrNull(1) ?: return@forEach
                        val e = world.getOrCreate(name)
                        e.transform.posX = parts.getOrNull(2)?.toFloatOrNull() ?: e.transform.posX
                        e.transform.posY = parts.getOrNull(3)?.toFloatOrNull() ?: e.transform.posY
                        e.transform.posZ = parts.getOrNull(4)?.toFloatOrNull() ?: e.transform.posZ
                        logs += "Moved '$name' -> (${e.transform.posX}, ${e.transform.posY}, ${e.transform.posZ})"
                    }
                    "rot" -> {
                        val name = parts.getOrNull(1) ?: return@forEach
                        val e = world.getOrCreate(name)
                        e.transform.rotX = parts.getOrNull(2)?.toFloatOrNull() ?: e.transform.rotX
                        e.transform.rotY = parts.getOrNull(3)?.toFloatOrNull() ?: e.transform.rotY
                        e.transform.rotZ = parts.getOrNull(4)?.toFloatOrNull() ?: e.transform.rotZ
                        logs += "Rotated '$name' -> (${e.transform.rotX}, ${e.transform.rotY}, ${e.transform.rotZ})"
                    }
                    "scale" -> {
                        val name = parts.getOrNull(1) ?: return@forEach
                        val e = world.getOrCreate(name)
                        e.transform.scaleX = parts.getOrNull(2)?.toFloatOrNull() ?: e.transform.scaleX
                        e.transform.scaleY = parts.getOrNull(3)?.toFloatOrNull() ?: e.transform.scaleY
                        e.transform.scaleZ = parts.getOrNull(4)?.toFloatOrNull() ?: e.transform.scaleZ
                        logs += "Scaled '$name' -> (${e.transform.scaleX}, ${e.transform.scaleY}, ${e.transform.scaleZ})"
                    }
                    "vel" -> {
                        val name = parts.getOrNull(1) ?: return@forEach
                        val e = world.getOrCreate(name)
                        e.velocity.vx = parts.getOrNull(2)?.toFloatOrNull() ?: e.velocity.vx
                        e.velocity.vy = parts.getOrNull(3)?.toFloatOrNull() ?: e.velocity.vy
                        e.velocity.vz = parts.getOrNull(4)?.toFloatOrNull() ?: e.velocity.vz
                        logs += "Velocity '$name' -> (${e.velocity.vx}, ${e.velocity.vy}, ${e.velocity.vz})"
                    }
                    "spin" -> {
                        val name = parts.getOrNull(1) ?: return@forEach
                        val e = world.getOrCreate(name)
                        e.velocity.spinYPerSec = parts.getOrNull(2)?.toFloatOrNull() ?: 45f
                        logs += "Spin '$name' = ${e.velocity.spinYPerSec} deg/s"
                    }
                    "mesh" -> {
                        val name = parts.getOrNull(1) ?: return@forEach
                        val path = parts.getOrNull(2) ?: return@forEach
                        val e = world.getOrCreate(name)
                        e.meshAsset = path
                        world.assets[name] = path
                        logs += "Mesh '$name' <- '$path'"
                    }
                    "asset" -> {
                        val key = parts.getOrNull(1) ?: return@forEach
                        val path = parts.getOrNull(2) ?: return@forEach
                        world.assets[key] = path
                        logs += "Asset '$key' = '$path'"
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
