package com.omnitium.ide

import com.omnitium.engine.FixedStepLoop
import com.omnitium.engine.OmnitiumScript
import com.omnitium.engine.World
import java.awt.BorderLayout
import java.awt.FlowLayout
import java.awt.Font
import java.io.File
import javax.swing.JButton
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JSplitPane
import javax.swing.JTextArea
import javax.swing.SwingUtilities
import javax.swing.Timer

fun main(args: Array<String>) {
    SwingUtilities.invokeLater {
        val frame = JFrame("Omnitium Game Engine IDE")
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.setSize(1120, 720)
        frame.layout = BorderLayout()

        val world = World()
        val consoleArea = JTextArea().apply {
            isEditable = false
            font = Font(Font.MONOSPACED, Font.PLAIN, 13)
        }
        val inspectorArea = JTextArea().apply {
            isEditable = false
            font = Font(Font.MONOSPACED, Font.PLAIN, 13)
        }

        val sampleFile = File("scripts/demo.omni")
        val defaultScript = if (sampleFile.exists()) {
            sampleFile.readText()
        } else {
            """
            # Omnitium Scene Script (.omni)
            spawn Player 0 0 0
            spin Player 60
            spawn Drone 3 1.5 -2
            vel Drone 0 0.5 0
            mesh Drone assets/drone.glb
            log Omnitium IDE ready
            """.trimIndent()
        }

        val editorArea = JTextArea(defaultScript).apply {
            font = Font(Font.MONOSPACED, Font.PLAIN, 14)
        }

        var running = false
        val loop = FixedStepLoop(
            onFixedUpdate = { dt -> world.stepPhysics(dt) },
            onFrame = {
                inspectorArea.text = buildString {
                    appendLine("Entities (${world.entities.size}) | Assets (${world.assets.size}):")
                    for (e in world.entities.values) {
                        val t = e.transform
                        appendLine(
                            " - ${e.name} [id=${e.id}] pos=(${"%.2f".format(t.posX)}, ${"%.2f".format(t.posY)}, ${"%.2f".format(t.posZ)}) " +
                                "rotY=${"%.1f".format(t.rotY)} mesh=${e.meshAsset ?: "none"}"
                        )
                    }
                }
            }
        )

        val simTimer = Timer(16) {
            if (running) {
                loop.tick(1f / 60f)
            }
        }
        simTimer.start()

        val runBtn = JButton("Run").apply {
            addActionListener {
                world.clear()
                val logs = mutableListOf<String>()
                OmnitiumScript.execute(editorArea.text, world, logs)
                consoleArea.text = logs.joinToString("\n")
                running = true
                loop.tick(0f)
            }
        }

        val stepBtn = JButton("Step 1 Frame").apply {
            addActionListener {
                running = false
                loop.tick(1f / 60f)
            }
        }

        val pauseBtn = JButton("Pause / Resume").apply {
            addActionListener { running = !running }
        }

        val saveBtn = JButton("Save scripts/demo.omni").apply {
            addActionListener {
                sampleFile.parentFile?.mkdirs()
                sampleFile.writeText(editorArea.text)
                consoleArea.append("\nSaved ${sampleFile.path}")
            }
        }

        val topBar = JPanel(FlowLayout(FlowLayout.LEFT)).apply {
            add(JLabel("Omnitium IDE"))
            add(runBtn)
            add(stepBtn)
            add(pauseBtn)
            add(saveBtn)
        }

        val rightSplit = JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            JScrollPane(inspectorArea),
            JScrollPane(consoleArea)
        ).apply { resizeWeight = 0.5 }

        val mainSplit = JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            JScrollPane(editorArea),
            rightSplit
        ).apply { resizeWeight = 0.6 }

        frame.add(topBar, BorderLayout.NORTH)
        frame.add(mainSplit, BorderLayout.CENTER)
        frame.setLocationRelativeTo(null)
        frame.isVisible = true
    }
}
