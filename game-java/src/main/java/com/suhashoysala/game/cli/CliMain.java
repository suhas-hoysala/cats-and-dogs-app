package com.suhashoysala.game.cli;

import java.util.Scanner;

import com.suhashoysala.game.model.GameMode;
import com.suhashoysala.game.state.GameState;

/**
 * CLI entrypoint: prompts for mode and initializes the single `GameState`.
 */
public class CliMain {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Select mode: 1) Single-player  2) Two-player");
        String sel = scanner.nextLine().trim();
        GameMode mode = "2".equals(sel) ? GameMode.TWO_PLAYER : GameMode.SINGLE_PLAYER;
        String providedWord = null;
        if (mode.isPromptWord()) {
            while (true) {
                System.out.print("Enter secret four-letter word: ");
                String w = scanner.nextLine().trim().toLowerCase();
                if (w.length() == 4 && w.chars().allMatch(ch -> ch >= 'a' && ch <= 'z')) {
                    providedWord = w;
                    break;
                }
                System.out.println("Invalid word. Try again.");
            }
        }

        // Initialize the global GameState with the chosen mode and a concrete game impl
        try(InteractiveCliGame impl = new InteractiveCliGame()) {
            GameState.INSTANCE.initialize(mode, providedWord, impl);
            impl.startInteractive();
        } catch (Exception e) {
            System.err.println("Error during game execution: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}
