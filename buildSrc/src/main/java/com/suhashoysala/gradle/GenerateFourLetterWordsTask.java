package com.suhashoysala.gradle;

import org.gradle.api.DefaultTask;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.TaskAction;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

public abstract class GenerateFourLetterWordsTask extends DefaultTask {

    @Input
    public abstract Property<String> getWordSourceUrl();

    @Input
    public abstract Property<Boolean> getUseDatamuse();

    @Input
    public abstract Property<Double> getDatamuseThreshold();

    @Input
    public abstract Property<Integer> getDatamuseMax();

    @Input
    public abstract Property<Boolean> getDisallowRepeatedLetters();

    @OutputFile
    public abstract RegularFileProperty getOutputFile();

    @TaskAction
    public void generate() throws Exception {
        File outFile = getOutputFile().get().getAsFile();
        outFile.getParentFile().mkdirs();


        if (getUseDatamuse().get()) {
            double threshold = getDatamuseThreshold().get();
            int max = getDatamuseMax().get();
            boolean disallowRepeat = getDisallowRepeatedLetters().get();
            Set<String> words = new TreeSet<>();
            // Query Datamuse per starting letter to get most popular words beginning with each letter
            for (char start = 'a'; start <= 'z'; start++) {
                String api = String.format("https://api.datamuse.com/words?sp=%c???&md=f&max=%d", start, max);
                getLogger().lifecycle("Querying Datamuse: {} (threshold={})", api, threshold);
                String raw;
                try (InputStream is = new URL(api).openStream()) {
                    raw = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                }
                // parse minimal JSON: look for objects with "word" and optional tags containing f:score
                String[] entries = raw.split("\\},?\\s*\\{"); // split between JSON objects roughly
                for (String entry : entries) {
                    int widx = entry.indexOf("\"word\"");
                    if (widx < 0) continue;
                    int col = entry.indexOf(':', widx);
                    if (col < 0) continue;
                    int q1 = entry.indexOf('"', col);
                    int q2 = entry.indexOf('"', q1 + 1);
                    if (q1 < 0 || q2 < 0) continue;
                    String word = entry.substring(q1 + 1, q2).trim().toLowerCase();
                    if (word.length() != 4) continue;
                    double score = Double.NaN;
                    int tagsIdx = entry.indexOf("\"tags\"");
                    if (tagsIdx >= 0) {
                        int tb = entry.indexOf('[', tagsIdx);
                        int te = entry.indexOf(']', tb);
                        if (tb >= 0 && te >= 0) {
                            String tags = entry.substring(tb + 1, te);
                            int fpos = tags.indexOf("f:");
                            if (fpos >= 0) {
                                int starti = fpos + 2;
                                int endi = starti;
                                while (endi < tags.length() && (Character.isDigit(tags.charAt(endi)) || tags.charAt(endi) == '.')) endi++;
                                try { score = Double.parseDouble(tags.substring(starti, endi)); } catch (Exception ex) { score = Double.NaN; }
                            }
                        }
                    }
                    if (Double.isNaN(score)) {
                        int sidx = entry.indexOf("\"score\"");
                        if (sidx >= 0) {
                            int c = entry.indexOf(':', sidx);
                            if (c >= 0) {
                                int e = c + 1;
                                while (e < entry.length() && (Character.isDigit(entry.charAt(e)) || entry.charAt(e) == '.')) e++;
                                try { score = Double.parseDouble(entry.substring(c + 1, e)); } catch (Exception ex) { score = Double.NaN; }
                            }
                        }
                    }
                    if (!Double.isNaN(score) && score >= threshold) {
                        // ensure word contains only a-z characters; otherwise log debug and skip
                        boolean validAlpha = word.chars().allMatch(ch -> ch >= 'a' && ch <= 'z');
                        if (!validAlpha) {
                            getLogger().debug("Skipping word with non a-z characters: '{}' ; raw entry: {}", word, entry);
                            continue;
                        }

                        if (disallowRepeat) {
                            boolean repeat = false;
                            boolean[] seen = new boolean[26];
                            for (char ch : word.toCharArray()) {
                                if (ch < 'a' || ch > 'z') {
                                    // defensive: should not happen due to validAlpha check above
                                    getLogger().debug("Unexpected char while checking repeats: word='{}' char='{}' entry={}", word, ch, entry);
                                    repeat = true;
                                    break;
                                }
                                int idx = ch - 'a';
                                if (seen[idx]) { repeat = true; break; }
                                seen[idx] = true;
                            }
                            if (repeat) continue;
                        }
                        words.add(word);
                    }
                }
            }
            try (Writer w = new OutputStreamWriter(new FileOutputStream(outFile), StandardCharsets.UTF_8)) {
                for (String wstr : words) {
                    w.write(wstr);
                    w.write('\n');
                }
            }
            getLogger().lifecycle("Wrote {} four-letter words to {}", words.size(), outFile.getPath());
        } else {
            String url = getWordSourceUrl().get();
            getLogger().lifecycle("Fetching words from: {}", url);
            String raw;
            try (InputStream is = new URL(url).openStream()) {
                raw = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            }
            Set<String> words = raw.lines()
                    .map(String::trim)
                    .map(String::toLowerCase)
                    .filter(s -> s.length() == 4 && s.chars().allMatch(ch -> ch >= 'a' && ch <= 'z'))
                    .collect(Collectors.toCollection(TreeSet::new));
            try (Writer w = new OutputStreamWriter(new FileOutputStream(outFile), StandardCharsets.UTF_8)) {
                for (String wstr : words) {
                    w.write(wstr);
                    w.write('\n');
                }
            }
            getLogger().lifecycle("Wrote {} four-letter words to {}", words.size(), outFile.getPath());
        }
    }
}
