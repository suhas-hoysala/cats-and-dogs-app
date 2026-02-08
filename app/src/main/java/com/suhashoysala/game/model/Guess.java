package com.suhashoysala.game.model;

import com.suhashoysala.game.state.GameState;

/**
 * Immutable Guess value. Use the factory `createAndRegister` to safely
 * create instances without leaking `this` during construction.
 */
public final class Guess {
    private final String secretWord;
    private final String guess;
    private final int dogs;
    private final int cats;
    private final int guessNumber;

    // private constructor: does not register the instance
    private Guess(String secretWord, String guess, int cats, int dogs, int guessNumber) {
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
        for (int i = 0; i < guess.length(); i++) {
            if (i < matchedGuess.length && matchedGuess[i]) continue;
            for (int j = 0; j < secret.length(); j++) {
                if (matchedSecret[j]) continue;
                if (i < guess.length() && guess.charAt(i) == secret.charAt(j)) {
                    dogsCount++;
                    matchedSecret[j] = true;
                    break;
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
}
