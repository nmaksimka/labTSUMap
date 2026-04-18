package com.tsu.tsumap.algorithms.AI.AILayers

import com.tsu.tsumap.algorithms.AI.Matrix
import kotlin.math.sqrt
import kotlin.random.Random

class DenseLayer(val inputSize: Int, val outputSize: Int) {
    private val weights = Matrix(outputSize, inputSize) { _, _ -> (Random.nextDouble() - 0.5) * sqrt(2.0 / inputSize) }
    private val bias = Matrix(outputSize, 1)
    fun forward(input: Matrix) = (weights * input) + bias
    fun setWeights(i: Int, j: Int, value: Double) { weights[i, j] = value }
    fun setBias(i: Int, j: Int, value: Double) { bias[i, j] = value }
}