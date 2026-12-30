package com.phundal.pathfinder

sealed class PathfinderException(message: String, cause: Throwable? = null) : Exception(message, cause)

class UsageException(message: String) : PathfinderException(message)

class InvalidRepoException(message: String) : PathfinderException(message)

class GitCommandException(message: String) : PathfinderException(message)

class NotAGradleProjectException(message: String) : PathfinderException(message)

class GradleConnectionFailure(message: String, cause: Throwable? = null) : PathfinderException(message, cause)
