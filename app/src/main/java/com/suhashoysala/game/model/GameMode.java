package com.suhashoysala.game.model;

public enum GameMode {
    SINGLE_PLAYER(1, false),
    TWO_PLAYER(2, true);

    private final int numPlayers;
    private final boolean promptWord;

    private GameMode(int numPlayers, boolean promptWord) {
        this.numPlayers = numPlayers;
        this.promptWord = promptWord;
    }

    public int getNumPlayers() {
        return numPlayers;
    }

    public boolean isPromptWord() {
        return promptWord;
    }
    
}
