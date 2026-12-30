package com.phundal.pathfinder

object ImpactAnalysis {

    /**
     * Given the set of directly-changed modules and the forward dependency graph
     * (module -> modules it depends on), returns every module that is transitively
     * affected: the changed modules themselves plus every module that transitively
     * depends on one of them.
     */
    fun computeAffectedModules(changedModules: Set<String>, graph: ModuleGraph): Set<String> {
        val reverse = mutableMapOf<String, MutableSet<String>>()
        for ((module, info) in graph) {
            for (dependency in info.dependencies) {
                reverse.getOrPut(dependency) { mutableSetOf() }.add(module)
            }
        }

        val affected = changedModules.toMutableSet()
        val queue = ArrayDeque(changedModules)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (dependent in reverse[current].orEmpty()) {
                if (affected.add(dependent)) {
                    queue.addLast(dependent)
                }
            }
        }
        return affected
    }
}
