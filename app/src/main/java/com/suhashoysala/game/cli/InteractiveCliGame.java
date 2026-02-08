package com.suhashoysala.game.cli;

import com.suhashoysala.game.Game;
import com.suhashoysala.game.model.GameMode;
import com.suhashoysala.game.model.Guess;
import com.suhashoysala.game.state.GameState;

import java.util.Scanner;

/**
 * Simple interactive CLI `Game` implementation. It delegates secret storage
 * to `GameState` and records guesses there.
 */
public class InteractiveCliGame implements Game {
    private final Scanner scanner = new Scanner(System.in);

    private final GameState state = GameState.INSTANCE;

    public InteractiveCliGame() {}

    @Override
    public GameMode getGameMode() {
        return state.getMode();
    }

    @Override
    public String promptWord() {
        // Not used here; App provides the word during initialization for two-player mode
        return state.getSecretWord();
    }

    public int startInteractive() {
        System.out.println("Starting game in " + getGameMode() + " mode.\nEnter guesses (type 'quit' to exit):");
        while (true) {
            System.out.print("> ");
            String line = scanner.nextLine().trim().toLowerCase();
            if (line.equals("quit") || line.equals("exit")) {
                System.out.println("Exiting.");
                return -1;
            }
            Guess g = Guess.createAndRegister(line);
            System.out.println("Cats: " + g.getCats() + ", Dogs: " + g.getDogs());
            if (g.getCats() == state.getSecretWord().length()) {
                System.out.println("You found the word!");
                return 1;
            }
        }
    }

    @Override
    public GameState getGameState() {
        return state;
    }
}
