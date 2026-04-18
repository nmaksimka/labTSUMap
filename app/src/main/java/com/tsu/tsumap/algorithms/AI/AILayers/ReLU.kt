package com.tsu.tsumap.algorithms.AI.AILayers

import com.tsu.tsumap.algorithms.AI.Matrix

class ReLU {
    fun forward(input: Matrix) = input.map { if (it > 0) it else 0.0 }
}