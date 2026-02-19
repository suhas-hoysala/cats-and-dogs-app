package com.suhashoysala.game.state;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.suhashoysala.game.Game;
import com.suhashoysala.game.dict.Dictionary;
import com.suhashoysala.game.model.GameMode;
import com.suhashoysala.game.model.Guess;

/**
 * Single application game state. Use `initialize(mode, optionalSecret)` at startup
 * to create the single game state instance. After initialization, callers can
 * access the `Game` implementation and the recorded guesses.
 */
public final class GameState {
    public static final GameState INSTANCE = new GameState();

    private volatile boolean initialized = false;
    private GameMode mode;
    private String secretWord;
    private final List<Guess> guesses = new ArrayList<>();
    private final List<String> previouslyPlayedGames = new ArrayList<>();

    private GameState() {}

    public synchronized void initialize(GameMode mode, String providedSecretWord, Game gameImpl) {
        if (initialized) {
            if (this.mode != mode) throw new IllegalStateException("GameState already initialized with a different mode");
            return;
        }
        this.mode = mode;
        if (mode.isPromptWord()) {
            if (providedSecretWord == null || providedSecretWord.isBlank()) {
                throw new IllegalArgumentException("Prompt mode requires a provided secret word");
            }
            this.secretWord = providedSecretWord.toLowerCase();
        } else {
            var words = Dictionary.getFourLetterWords();
            if (words == null || words.isEmpty()) {
                // fallback
                this.secretWord = "word";
            } else {
                this.secretWord = words.stream()
                    .skip((int) (Math.random() * words.size()))
                    .findFirst()
                    .orElse("word");
            }
        }
        this.initialized = true;
    }

    public String getSecretWord() {
        ensureInit();
        return secretWord;
    }

    public GameMode getMode() {
        ensureInit();
        return mode;
    }

    public synchronized void recordGuess(Guess g) {
        ensureInit();
        guesses.add(g);
    }

    public List<Guess> getGuesses() {
        ensureInit();
        return Collections.unmodifiableList(guesses);
    }

    // record an identifier for a saved game snapshot (e.g. uuid-timestamp)
    public synchronized void addPreviouslyPlayedGame(String id) {
        previouslyPlayedGames.add(id);
    }

    // expose previously played game ids for consumers
    public List<String> getPreviouslyPlayedGames() {
        return Collections.unmodifiableList(previouslyPlayedGames);
    }

    // reset runtime state so a new game may be started; keep previouslyPlayedGames
    public synchronized void clear() {
        this.initialized = false;
        this.mode = null;
        this.secretWord = null;
        this.guesses.clear();
    }

    private void ensureInit() {
        if (!initialized) throw new IllegalStateException("GameState is not initialized");
    }

}
