package com.example.urduhandwritingrecognizer

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.view.ViewGroup
import android.view.Gravity
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog

class MainActivity : AppCompatActivity() {
    private lateinit var recognizer: CharacterRecognizer
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        recognizer = CharacterRecognizer(this)
        val drawingCanvas = DrawingCanvasView(this)

        val resultText = TextView(this)
        val recognizeButton = Button(this).apply {
            text = "Recognize"
            setOnClickListener {
                val image = recognizer.preprocess(drawingCanvas.snapshot())
                val scores = recognizer.predict(image)
                val choices = scores.indices
                    .sortedByDescending { scores[it] }
                    .take(3)
                    .map { index ->
                        "${recognizer.label(index)}: ${"%.1f".format(scores[index] * 100)}%"
                    }

                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Choose a character")
                    .setItems(choices.toTypedArray()) { _, selected ->
                        resultText.text = choices[selected].substringBefore(":")
                    }
                    .show()
            }
        }
        val clearButton = Button(this).apply {
            text = "Clear"
            setOnClickListener {
                drawingCanvas.clearCanvas()
            }
        }
        val undoButton = Button(this).apply {
            text = "Undo"
            setOnClickListener {
                drawingCanvas.undoLastStroke()
            }
        }

        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(undoButton)
            addView(clearButton)
            addView(
                drawingCanvas,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    0,
                    1f
                )
            )
            addView(recognizeButton)
            addView(resultText)
        }
        setContentView(screen)
    }
    override fun onDestroy() {
        recognizer.close()
        super.onDestroy()
    }
}
