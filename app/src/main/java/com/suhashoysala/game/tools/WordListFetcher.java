package com.suhashoysala.game.tools;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * A small CLI utility to download an English word list and print or write four-letter words.
 * This class can be executed from Gradle using `JavaExec` by other projects that depend on this jar.
 */
public class WordListFetcher {
    public static void main(String[] args) throws Exception {
        String src = args.length > 0 ? args[0] : "https://raw.githubusercontent.com/dwyl/english-words/master/words_alpha.txt";
        String outPath = args.length > 1 ? args[1] : null; // if null -> print to stdout
        Set<String> words = fetchFourLetterWords(src);
        if (outPath == null) {
            words.forEach(System.out::println);
            System.err.println("Total: " + words.size());
        } else {
            File out = new File(outPath);
            out.getParentFile().mkdirs();
            try (PrintWriter pw = new PrintWriter(out, "UTF-8")) {
                words.forEach(pw::println);
            }
            System.err.println("Wrote " + words.size() + " words to " + out.getPath());
        }
    }

    public static Set<String> fetchFourLetterWords(String sourceUrl) throws IOException {
        String raw;
        try (InputStream is = new URL(sourceUrl).openStream()) {
            raw = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
        Set<String> out = new LinkedHashSet<>();
        for (String line : raw.split("\r?\n")) {
            String w = line.trim().toLowerCase();
            if (w.length() == 4 && w.chars().allMatch(ch -> ch >= 'a' && ch <= 'z')) {
                out.add(w);
            }
        }
        return out;
    }
}
