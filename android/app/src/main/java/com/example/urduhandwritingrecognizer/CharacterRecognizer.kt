package com.example.urduhandwritingrecognizer

import android.content.Context
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import org.json.JSONArray
import org.json.JSONObject

class CharacterRecognizer(context: Context) {
    private val interpreter: Interpreter
    private val classNames: List<String>
    private val urduLabels: JSONObject

    init {
        val modelBytes = context.assets
            .open("character_cnn.tflite")
            .use { it.readBytes() }

        val modelBuffer = ByteBuffer
            .allocateDirect(modelBytes.size)
            .order(ByteOrder.nativeOrder())
            .apply {
                put(modelBytes)
                rewind()
            }

        interpreter = Interpreter(modelBuffer)
        classNames = context.assets.open("class_names.json").bufferedReader().use {
            val array = JSONArray(it.readText())
            List(array.length()) { index -> array.getString(index) }
        }
        urduLabels = context.assets.open("urdu_labels.json").bufferedReader().use {
            JSONObject(it.readText())
        }
    }

    fun predict(image: Bitmap): FloatArray {
        val input = ByteBuffer.allocateDirect(28 * 28 * 4)
            .order(ByteOrder.nativeOrder())

        for (y in 0 until 28) {
            for (x in 0 until 28) {
                input.putFloat(Color.red(image.getPixel(x, y)).toFloat())
            }
        }
        input.rewind()

        val output = Array(1) { FloatArray(40) }
        interpreter.run(input, output)
        return output[0]
    }
    fun close() {
        interpreter.close()
    }
    fun preprocess(source: Bitmap): Bitmap {
        var left = source.width
        var top = source.height
        var right = -1
        var bottom = -1

        for (y in 0 until source.height) {
            for (x in 0 until source.width) {
                if (Color.red(source.getPixel(x, y)) < 128) {
                    left = minOf(left, x)
                    top = minOf(top, y)
                    right = maxOf(right, x)
                    bottom = maxOf(bottom, y)
                }
            }
        }

        val result = Bitmap.createBitmap(28, 28, Bitmap.Config.ARGB_8888)
        if (right < left) {
            result.eraseColor(Color.WHITE)
            return result
        }

        val cropWidth = right - left + 1
        val cropHeight = bottom - top + 1
        val scale = 24f / maxOf(cropWidth, cropHeight)
        val width = (cropWidth * scale).toInt().coerceAtLeast(1)
        val height = (cropHeight * scale).toInt().coerceAtLeast(1)

        Canvas(result).apply {
            drawColor(Color.WHITE)
            drawBitmap(
                source,
                Rect(left, top, right + 1, bottom + 1),
                Rect((28 - width) / 2, (28 - height) / 2,
                    (28 - width) / 2 + width, (28 - height) / 2 + height),
                Paint(Paint.FILTER_BITMAP_FLAG)
            )
        }
        return result
    }

    fun character(index: Int): String = urduLabels.getString(classNames[index])

    fun label(index: Int): String = "${character(index)} [${classNames[index]}]"

    fun randomIndex(): Int = classNames.indices.random()
}
