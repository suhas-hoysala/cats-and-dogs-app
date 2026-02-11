package com.suhashoysala.game.cli;

import java.io.File;
import java.io.IOException;
import java.util.Scanner;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.suhashoysala.game.Game;
import com.suhashoysala.game.model.GameMode;
import com.suhashoysala.game.model.Guess;
import com.suhashoysala.game.state.GameState;

/**
 * Simple interactive CLI `Game` implementation. It delegates secret storage
 * to `GameState` and records guesses there.
 */
public class InteractiveCliGame implements Game {

    private final GameState state = GameState.INSTANCE;

    private final transient Scanner scanner = new Scanner(System.in);

    public InteractiveCliGame() {
    }

    @Override
    public GameMode getGameMode() {
        return state.getMode();
    }

    @Override
    public String promptWord() {
        // Not used here; App provides the word during initialization for two-player
        // mode
        return state.getSecretWord();
    }

    public int startInteractive() {
        System.out.println("Starting game in " + getGameMode() + " mode.\nEnter guesses (type 'quit' to exit):");
        while (true) {
            System.out.print("> ");
            String line = scanner.nextLine().trim().toLowerCase();
            try {
                Guess g = Guess.createAndRegister(line);
                System.out.println("Cats: " + g.getCats() + ", Dogs: " + g.getDogs());
                if (g.getCats() == state.getSecretWord().length()) {
                    System.out.println("You found the word!");
                    return 1;
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid guess: " + e.getMessage());
            }
        }
    }

    @Override
    public GameState getGameState() {
        return state;
    }

    @Override
    public void close() {
        ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        File outDir = new File(System.getProperty("user.dir"), "build/game-output");
        outDir.mkdirs();
        File outFile = new File(outDir, "game-" + System.currentTimeMillis() + ".json");
        try {
            mapper.writeValue(outFile, this);
        } catch (IOException e) {
            // best-effort: print to stderr if writing fails
            System.err.println("Failed to write game snapshot: " + e.getMessage());
        }
    }
}
