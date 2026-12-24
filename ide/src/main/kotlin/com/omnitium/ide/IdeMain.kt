package com.omnitium.ide

import com.omnitium.engine.FixedStepLoop
import com.omnitium.engine.GameEntity
import com.omnitium.engine.OmnitiumScript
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
        val frame = JFrame("Omnitium Engine IDE")
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.setSize(1024, 680)
        frame.layout = BorderLayout()

        val entities = linkedMapOf<String, GameEntity>()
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
            pos Drone 3 2.0 -2
            log Omnitium IDE initialized
            """.trimIndent()
        }

        val editorArea = JTextArea(defaultScript).apply {
            font = Font(Font.MONOSPACED, Font.PLAIN, 14)
        }

        var running = false
        val loop = FixedStepLoop(
            onFixedUpdate = { dt ->
                entities.values.forEach { e ->
                    if (e.spinYPerSec != 0f) {
                        e.transform.rotY = (e.transform.rotY + e.spinYPerSec * dt) % 360f
                    }
                }
            },
            onFrame = {
                val text = buildString {
                    appendLine("Entities (${entities.size}):")
                    entities.values.forEach { e ->
                        val t = e.transform
                        appendLine(" - ${e.name} [id=${e.id}] pos=(${"%.2f".format(t.posX)}, ${"%.2f".format(t.posY)}, ${"%.2f".format(t.posZ)}) rotY=${"%.1f".format(t.rotY)} deg")
                    }
                }
                inspectorArea.text = text
            }
        )

        val simTimer = Timer(16) {
            if (running) {
                loop.tick(1f / 60f)
            }
        }
        simTimer.start()

        val runBtn = JButton("Run Script").apply {
            addActionListener {
                entities.clear()
                val logs = mutableListOf<String>()
                OmnitiumScript.execute(editorArea.text, entities, logs)
                consoleArea.text = logs.joinToString("\n")
                running = true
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
