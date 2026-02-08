package com.suhashoysala.game.dict;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Loads cached four-letter words from the classpath resource `four-letter-words.txt`.
 * If the resource is missing, returns an empty set. This class is safe to use when
 * the project is included as a library jar or when the jar is an uber/fat jar.
 */
public final class Dictionary {
    private static final String RESOURCE = "four-letter-words.txt";

    private Dictionary() {}

    public static Set<String> loadFourLetterWords() {
        InputStream is = Dictionary.class.getClassLoader().getResourceAsStream(RESOURCE);
        if (is == null) {
            return Collections.emptySet();
        }
        try (BufferedReader r = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            return r.lines().map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toCollection(HashSet::new));
        } catch (Exception e) {
            return Collections.emptySet();
        }
    }
}
