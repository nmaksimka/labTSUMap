package com.tsu.tsumap.algorithms.AI

import android.content.Context
import com.tsu.tsumap.algorithms.AI.AILayers.*

class NeuralNetwork {
    private val layers = mutableListOf<Any>()
    fun addDense(inputSize: Int, outputSize: Int) { layers.add(DenseLayer(inputSize, outputSize)) }
    fun addReLU() { layers.add(ReLU()) }
    fun predict(input: Matrix): Matrix = softmax(forwardRaw(input))
    private fun forwardRaw(input: Matrix): Matrix {
        var current = input
        layers.forEach { current = when (it) { is DenseLayer -> it.forward(current); is ReLU -> it.forward(current); else -> current } }
        return current
    }
    fun loadWeightsFromFile(context: Context, filename: String) {
        val lines = context.assets.open(filename).bufferedReader().readLines()
        var idx = 0
        layers.filterIsInstance<DenseLayer>().forEach { layer ->
            for (i in 0 until layer.outputSize) for (j in 0 until layer.inputSize) layer.setWeights(i, j, lines[idx++].toDouble())
            for (i in 0 until layer.outputSize) layer.setBias(i, 0, lines[idx++].toDouble())
        }
    }
}