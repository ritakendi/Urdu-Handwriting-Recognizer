package com.example.urduhandwritingrecognizer

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var recognizer: CharacterRecognizer
    private var recognizedText = ""
    private var practiceTarget: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        recognizer = CharacterRecognizer(this)

        val canvas = DrawingCanvasView(this)
        val prompt = TextView(this).apply { text = "Draw an Urdu character" }
        val result = TextView(this).apply {
            gravity = Gravity.END
            textDirection = View.TEXT_DIRECTION_RTL
        }

        val undo = button("Undo") { canvas.undoLastStroke() }
        val clear = button("Clear") {
            canvas.clearCanvas()
        }
        val practice = button("Practice") {
            val target = recognizer.randomIndex()
            practiceTarget = target
            recognizedText = ""
            canvas.clearCanvas()
            result.text = ""
            prompt.text = "Draw: ${recognizer.label(target)}"
        }
        val backspace = button("Backspace") {
            if (recognizedText.isNotEmpty()) recognizedText = recognizedText.dropLast(1)
            result.text = recognizedText
        }
        val clearText = button("Clear text") {
            recognizedText = ""
            result.text = ""
        }
        val recognize = button("Recognize") {
            val scores = recognizer.predict(recognizer.preprocess(canvas.snapshot()))
            val ranked = scores.indices.sortedByDescending { scores[it] }.take(3)
            val choices = ranked.map { index ->
                "${recognizer.label(index)} — ${"%.1f".format(scores[index] * 100)}%"
            }
            AlertDialog.Builder(this)
                .setTitle("Choose a character")
                .setItems(choices.toTypedArray()) { _, choice ->
                    val selected = ranked[choice]
                    val character = recognizer.character(selected)
                    val target = practiceTarget
                    result.text = when {
                        target == null -> {
                            recognizedText += character
                            canvas.clearCanvas()
                            recognizedText
                        }
                        target == selected -> {
                            practiceTarget = null
                            recognizedText = character
                            prompt.text = "Correct! Tap Practice for another letter."
                            "✓ $character"
                        }
                        else -> "Try again: ${recognizer.character(target)}"
                    }
                }
                .show()
        }
        val copy = button("Copy") {
            selectedTextOrWarn()?.let {
                val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Urdu text", it))
                Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show()
            }
        }
        val save = button("Save") {
            selectedTextOrWarn()?.let {
                openFileOutput("saved_urdu.txt", MODE_APPEND).bufferedWriter().use { file ->
                    file.appendLine(it)
                }
                Toast.makeText(this, "Saved in this app", Toast.LENGTH_SHORT).show()
            }
        }
        val share = button("Share") {
            selectedTextOrWarn()?.let {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, it)
                }
                startActivity(Intent.createChooser(intent, "Share Urdu text"))
            }
        }
        val saved = button("Saved") {
            val file = getFileStreamPath("saved_urdu.txt")
            val entries = if (file.exists()) file.readLines().filter { it.isNotBlank() } else emptyList()
            if (entries.isEmpty()) {
                AlertDialog.Builder(this).setMessage("No saved text yet.")
                    .setPositiveButton("OK", null).show()
            } else {
                AlertDialog.Builder(this).setTitle("Saved text")
                    .setItems(entries.toTypedArray()) { _, index ->
                        recognizedText = entries[index]
                        result.text = recognizedText
                    }.show()
            }
        }

        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(prompt)
            addView(buttonRow(undo, clear, practice))
            addView(buttonRow(backspace, clearText))
            addView(canvas, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            ))
            addView(recognize)
            addView(result)
            addView(buttonRow(copy, save, share, saved))
        }
        setContentView(screen)
    }

    private fun button(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text
        setOnClickListener { action() }
    }

    private fun buttonRow(vararg buttons: Button) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        buttons.forEach {
            addView(it, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
    }

    private fun selectedTextOrWarn(): String? {
        if (recognizedText.isBlank()) {
            Toast.makeText(this, "Recognize or select a character first", Toast.LENGTH_SHORT).show()
            return null
        }
        return recognizedText
    }

    override fun onDestroy() {
        recognizer.close()
        super.onDestroy()
    }
}
