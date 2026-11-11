package dev.brainrot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Word matching with no Bukkit dependency, so it can be unit tested.
// Case-insensitive with word boundaries: "67" matches "67!" but not "670".
// A trailing s or 's also matches ("sigmas", "diddy's"). Phrases like
// "fanum tax" match with any whitespace between the words.
public final class WordMatcher {

    private final List<String> words;
    private final List<Pattern> patterns;

    public WordMatcher(List<String> words) {
        this.words = List.copyOf(words);
        this.patterns = new ArrayList<>(words.size());
        for (String word : words) {
            patterns.add(compile(word));
        }
    }

    static Pattern compile(String word) {
        String trimmed = word.trim().toLowerCase(Locale.ROOT);
        if (trimmed.isEmpty()) {
            // Never matches.
            return Pattern.compile("(?!)");
        }
        // Quote each token separately so a phrase like "fanum tax" allows
        // any whitespace between the words.
        String[] tokens = trimmed.split("\\s+");
        StringBuilder core = new StringBuilder();
        for (int i = 0; i < tokens.length; i++) {
            if (i > 0) {
                core.append("\\s+");
            }
            core.append(Pattern.quote(tokens[i]));
        }
        boolean numeric = trimmed.matches("[0-9][0-9\\-]*");
        // Allow a trailing plural / possessive for alphabetic words only.
        String suffix = numeric ? "" : "(?:'s|s)?";
        String regex = "(?<![A-Za-z0-9])" + core + suffix + "(?![A-Za-z0-9])";
        return Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    /** Returns the first configured word found in {@code message}, if any. */
    public Optional<String> find(String message) {
        if (message == null || message.isEmpty()) {
            return Optional.empty();
        }
        for (int i = 0; i < patterns.size(); i++) {
            Matcher m = patterns.get(i).matcher(message);
            if (m.find()) {
                return Optional.of(words.get(i));
            }
        }
        return Optional.empty();
    }

    public boolean contains(String message) {
        return find(message).isPresent();
    }

    public List<String> words() {
        return words;
    }
}
