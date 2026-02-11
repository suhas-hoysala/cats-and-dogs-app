package com.suhashoysala.game.model;

import java.util.HashMap;
import java.util.Map;

import com.suhashoysala.game.dict.Dictionary;
import com.suhashoysala.game.state.GameState;

/**
 * Immutable Guess value. Use the factory `createAndRegister` to safely
 * create instances without leaking `this` during construction.
 */
public final class Guess {
    private final String secretWord;
    private final String guess;
    private final Integer dogs;
    private final Integer cats;
    private final int guessNumber;

    // private constructor: does not register the instance
    private Guess(String secretWord, String guess, Integer cats, Integer dogs, int guessNumber) {
        this.secretWord = secretWord;
        this.guess = guess;
        this.cats = cats;
        this.dogs = dogs;
        this.guessNumber = guessNumber;
    }

    /**
     * Factory that creates a Guess using the global `GameState` and registers
     * it after construction to avoid leaking `this` from the constructor.
     */
    public static Guess createAndRegister(String guessInput) {
        return createAndRegister(guessInput, null);
    }
    public static Guess createAndRegister(String guessInput, Guess lastGuess) {
        String secret = GameState.INSTANCE.getSecretWord();
        String guess = guessInput == null ? "" : guessInput.toLowerCase();

        if (Dictionary.getFourLetterWords() != null && !Dictionary.getFourLetterWords().isEmpty()) {
            if (guess.length() != secret.length()) {
                throw new IllegalArgumentException("Guess must be " + secret.length() + " letters");
            }

            if (!Dictionary.getFourLetterWords().contains(guess)) {
                throw new IllegalArgumentException("Guess must be a valid word");
            }
        }

        int catsCount = 0;
        int dogsCount = 0;
        boolean[] matchedSecret = new boolean[secret.length()];
        boolean[] matchedGuess = new boolean[guess.length()];

        int len = Math.min(secret.length(), guess.length());
        for (int i = 0; i < len; i++) {
            if (secret.charAt(i) == guess.charAt(i)) {
                catsCount++;
                matchedSecret[i] = true;
                matchedGuess[i] = true;
            }
        }

        Map<Character, Integer> unmatchedSecretChars = new HashMap<>();

        for (int i = 0; i < secret.length(); i++) {
            if (!matchedSecret[i]) {
                char c = secret.charAt(i);
                unmatchedSecretChars.put(c, unmatchedSecretChars.getOrDefault(c, 0) + 1);
            }
        }

        for (int i = 0; i < guess.length(); i++) {
            if (!matchedGuess[i]) {
                char c = guess.charAt(i);
                Integer count = unmatchedSecretChars.get(c);
                if (count != null && count > 0) {
                    dogsCount++;
                    unmatchedSecretChars.put(c, count - 1);
                }
            }
        }

        int guessNumber;

        if (lastGuess == null) {
            guessNumber = 1;
        } else {
            guessNumber = lastGuess.guessNumber + 1;
        }

        Guess g = new Guess(secret, guess, catsCount, dogsCount, guessNumber);
        GameState.INSTANCE.recordGuess(g); // register after fully constructed
        return g;
    }   

    public static Guess errorGuess(String guessInput, Guess lastGuess, String errorMessage) {
        String secret = GameState.INSTANCE.getSecretWord();
        String guess = guessInput == null ? "" : guessInput.toLowerCase();
        return new Guess(secret, guess, null, null, lastGuess.guessNumber);
    }

    public String getWord() {
        return secretWord;
    }

    public int getDogs() {
        return dogs;
    }

    public int getCats() {
        return cats;
    }

    public String getGuess() {
        return guess;
    }

    public int getGuessNumber() {
        return guessNumber;
    }
}
