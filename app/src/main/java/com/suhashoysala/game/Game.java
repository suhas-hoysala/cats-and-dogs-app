package com.suhashoysala.game;

import com.suhashoysala.game.dict.Dictionary;
import com.suhashoysala.game.model.GameMode;
import com.suhashoysala.game.state.GameState;

/**
 * Public game interface. Concrete implementations provide interactive behaviour
 * and any necessary secret generation logic.
 */
public interface Game {

    GameMode getGameMode();

    String promptWord();

    GameState getGameState();

    /**
     * Obtain a secret word when implementations use words.
     */
    default String obtainSecretWord() {
        if (getGameMode().isPromptWord()) {
            return promptWord();
        } else {
            return Dictionary.loadFourLetterWords().stream().findAny().orElse("word");
        }
    }

}
