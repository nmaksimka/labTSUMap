package com.tsu.tsumap.algorithms

class DecisionTree {
    class Node {
        var attribute: String? = null
        val children = mutableMapOf<String, Node>()
        var result: String? = null
        constructor(result: String) { this.result = result }
        constructor()
    }

    fun buildTree(data: List<Map<String, String>>, target: String): Node {
        if (data.isEmpty()) return Node("Неизвестно")
        val outcomes = data.map { it[target] }.distinct()
        if (outcomes.size == 1) return Node(outcomes.first() ?: "Неизвестно")
        val bestAttr = data.first().keys.firstOrNull { it != target } ?: return Node(mostCommon(data, target))
        val node = Node().apply { attribute = bestAttr }
        data.groupBy { it[bestAttr] ?: "" }.forEach { (value, subset) -> node.children[value] = buildTree(subset, target) }
        return node
    }

    fun predict(node: Node, input: Map<String, String>): String {
        if (node.result != null) return node.result!!
        val child = node.children[input[node.attribute] ?: ""] ?: return "Неизвестно"
        return predict(child, input)
    }

    private fun mostCommon(data: List<Map<String, String>>, target: String): String =
        data.groupBy { it[target] }.maxByOrNull { it.value.size }?.key ?: "Неизвестно"
}