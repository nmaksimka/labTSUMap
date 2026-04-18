package com.tsu.tsumap.algorithms.AI

import android.content.Context
import com.tsu.tsumap.algorithms.AI.AILayers.*

object NeuralAlgorithm {
    private lateinit var network: NeuralNetwork

    fun init(context: Context) {
        if (!::network.isInitialized) {
            network = NeuralNetwork()
            network.addDense(2500, 512)
            network.addReLU()
            network.addDense(512, 256)
            network.addReLU()
            network.addDense(256, 128)
            network.addReLU()
            network.addDense(128, 64)
            network.addReLU()
            network.addDense(64, 10)
            network.loadWeightsFromFile(context, "weights_50x50.txt")
        }
    }

    fun recognizeDigit(matrix: Matrix): Int {
        val prepared = centerAndScaleTo50x50(matrix)
        val output = network.predict(prepared)
        var maxIdx = 0
        for (i in 1 until 10) if (output[i, 0] > output[maxIdx, 0]) maxIdx = i
        return maxIdx
    }

    private fun centerAndScaleTo50x50(matrix50: Matrix): Matrix {
        var minX = 50; var maxX = -1; var minY = 50; var maxY = -1
        var hasDrawing = false
        for (y in 0 until 50) for (x in 0 until 50) if (matrix50[y * 50 + x, 0] > 0) {
            hasDrawing = true; if (x < minX) minX = x; if (x > maxX) maxX = x; if (y < minY) minY = y; if (y > maxY) maxY = y
        }
        if (!hasDrawing) return Matrix(2500, 1)
        val width = maxX - minX + 1; val height = maxY - minY + 1
        val scale = minOf(40.0 / width, 40.0 / height)
        val newW = (width * scale).toInt(); val newH = (height * scale).toInt()
        val result = Matrix(2500, 1)
        val offX = (50 - newW) / 2; val offY = (50 - newH) / 2
        for (ty in 0 until newH) for (tx in 0 until newW) {
            var sum = 0.0; var cnt = 0
            val sx0 = (minX + tx / scale).toInt().coerceIn(0, 49); val sx1 = (minX + (tx+1)/scale).toInt().coerceIn(0, 49)
            val sy0 = (minY + ty / scale).toInt().coerceIn(0, 49); val sy1 = (minY + (ty+1)/scale).toInt().coerceIn(0, 49)
            for (sy in sy0..sy1) for (sx in sx0..sx1) { sum += matrix50[sy * 50 + sx, 0]; cnt++ }
            val dx = tx + offX; val dy = ty + offY
            if (dx in 0..49 && dy in 0..49 && cnt > 0) result[dy * 50 + dx, 0] = sum / cnt
        }
        return result
    }
}