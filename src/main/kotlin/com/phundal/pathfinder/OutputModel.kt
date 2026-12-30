package com.phundal.pathfinder

import kotlinx.serialization.Serializable

@Serializable
data class PathfinderResult(
    val branch: String,
    val head: String,
    val timestamp: String,
    val affectedModules: List<String>,
    val affectedModuleCount: Int
)
