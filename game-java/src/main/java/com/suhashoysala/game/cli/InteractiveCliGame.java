package com.suhashoysala.game.cli;

import java.io.File;
import java.io.IOException;
import java.util.Scanner;
import java.util.UUID;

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
                    String id = saveSnapshotAndRecord();
                    System.out.println("Saved game snapshot: " + id);

                    System.out.print("Start a new game? (y/n): ");
                    String resp = scanner.nextLine().trim().toLowerCase();
                    if (resp.equals("y") || resp.equals("yes")) {
                        state.clear();
                        System.out.println("Game state cleared. Start a new game using the app initialization.");
                        return 0;
                    }

                    return 1;
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid guess: " + e.getMessage());
            } catch (IOException e) {
                System.err.println("Failed to write game snapshot: " + e.getMessage());
            }
        }
    }

    @Override
    public GameState getGameState() {
        return state;
    }

    @Override
    public void close() {
        try {
            String id = saveSnapshotAndRecord();
            System.out.println("Saved game snapshot on close: " + id);
        } catch (IOException e) {
            System.err.println("Failed to write game snapshot: " + e.getMessage());
        }
    }

    private String saveSnapshotAndRecord() throws IOException {
        ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        File outDir = new File(System.getProperty("user.dir"), "build/game-output");
        outDir.mkdirs();
        String uuid = UUID.randomUUID().toString();
        long ts = System.currentTimeMillis();
        String id = uuid + "-" + ts;
        File outFile = new File(outDir, "game-" + id + ".json");
        mapper.writeValue(outFile, this);
        // record for later access
        state.addPreviouslyPlayedGame(id);
        return id;
    }
}
