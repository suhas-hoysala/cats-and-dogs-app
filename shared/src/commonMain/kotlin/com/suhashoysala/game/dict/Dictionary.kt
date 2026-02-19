package com.suhashoysala.game.dict

/**
 * Simple dictionary for common code. For JS we rely on this embedded fallback.
 * JVM actual implementations could read the resource from the classpath if desired.
 */
object Dictionary {
    private val FOUR = setOf("word", "game", "time", "play", "ball", "tree", "frog", "lion", "fish", "moon")

    fun getFourLetterWords(): Set<String> = FOUR
}
