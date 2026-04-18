package com.tsu.tsumap.algorithms.AI.AILayers

import com.tsu.tsumap.algorithms.AI.Matrix
import kotlin.math.exp

fun softmax(input: Matrix): Matrix {
    val maxVal = (0 until input.rows).maxOf { input[it, 0] }
    val exp = input.map { exp(it - maxVal) }
    val sum = exp.sum()
    return exp.map { it / sum }
}