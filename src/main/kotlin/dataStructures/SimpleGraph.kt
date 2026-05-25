package org.splashform.bmmUtils.dataStructures

open class SimpleGraph<T> {
    private val adj: MutableMap<T, MutableList<T>> = mutableMapOf()

    fun addVertex(v: T) {
        adj.putIfAbsent(v, mutableListOf())
    }

    fun addEdge(from: T, to: T, bidirectional: Boolean = false) {
        adj.getOrPut(from) { mutableListOf() }.add(to)
        if (bidirectional)
            adj.getOrPut(to) { mutableListOf() }.add(from)
    }

    fun neighbors(v: T): List<T> = adj[v].orEmpty()

    fun vertices(): Set<T> = adj.keys

    fun hasVertex(v: T): Boolean = adj.containsKey(v)

    // generate path between two vertices, or empty list if none.
    fun pathBetween(start: T, end: T): List<T> {
        require(start != end) { "Cannot generate path between same vertex" }
        require(hasVertex(start)) { "Vertex $start does not exist" }
        require(hasVertex(end)) { "Vertex $end does not exist" }

        if (start == end) return listOf(start)
        if (start !in adj || end !in adj) return emptyList()

        val queue: ArrayDeque<T> = ArrayDeque()
        val parent: MutableMap<T, T?> = mutableMapOf()
        val visited: MutableSet<T> = mutableSetOf()

        queue.add(start)
        visited.add(start)
        parent[start] = null

        // BFS search
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            if (current == end) break

            for (n in neighbors(current)) {
                if (n !in visited) {
                    visited.add(n)
                    parent[n] = current
                    queue.add(n)
                }
            }
        }

        // Reconstruct path from end to start
        if (end !in parent) return emptyList()

        val result = mutableListOf<T>()
        var cur: T? = end
        while (cur != null) {
            result.add(cur)
            cur = parent[cur]
        }
        result.reverse()
        return result
    }
}
