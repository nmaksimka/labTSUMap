package com.tsu.tsumap.algorithms.AI

class Matrix(val rows: Int, val cols: Int, init: ((Int, Int) -> Double)? = null) {
    private val data = DoubleArray(rows * cols).apply { init?.let { f -> for (r in 0 until rows) for (c in 0 until cols) this[r * cols + c] = f(r, c) } }
    operator fun get(r: Int, c: Int) = data[r * cols + c]
    operator fun set(r: Int, c: Int, value: Double) { data[r * cols + c] = value }
    fun map(transform: (Double) -> Double) = Matrix(rows, cols) { r, c -> transform(this[r, c]) }
    operator fun times(other: Matrix): Matrix {
        require(cols == other.rows)
        return Matrix(rows, other.cols) { r, c -> var s = 0.0; for (k in 0 until cols) s += this[r, k] * other[k, c]; s }
    }
    operator fun plus(other: Matrix): Matrix {
        require(rows == other.rows && cols == other.cols)
        return Matrix(rows, cols) { r, c -> this[r, c] + other[r, c] }
    }
    fun sum(): Double = data.sum()
}