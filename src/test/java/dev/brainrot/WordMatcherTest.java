package dev.brainrot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class WordMatcherTest {

    private static final WordMatcher MATCHER = new WordMatcher(List.of(
            "diddy", "67", "6-7", "sigma", "goon", "gooning", "skibidi",
            "fanum tax", "ohio", "rizz"));

    @Test
    void basicWordsMatch() {
        assertEquals(Optional.of("diddy"), MATCHER.find("did you see diddy lol"));
        assertEquals(Optional.of("sigma"), MATCHER.find("im so sigma"));
        assertEquals(Optional.of("skibidi"), MATCHER.find("skibidi toilet"));
    }

    @Test
    void caseInsensitive() {
        assertEquals(Optional.of("sigma"), MATCHER.find("SIGMA"));
        assertEquals(Optional.of("diddy"), MATCHER.find("DiDdY"));
        assertEquals(Optional.of("67"), MATCHER.find("67 IS THE BEST"));
    }

    @Test
    void punctuationDoesNotHideAWord() {
        assertEquals(Optional.of("sigma"), MATCHER.find("sigma!"));
        assertEquals(Optional.of("diddy"), MATCHER.find("(diddy)"));
        assertEquals(Optional.of("67"), MATCHER.find("score: 67, nice"));
    }

    @Test
    void numbersNeedBoundaries() {
        assertFalse(MATCHER.contains("I scored 670 points"));
        assertFalse(MATCHER.contains("167 is my number"));
        assertTrue(MATCHER.contains("67"));
        assertTrue(MATCHER.contains("it was 67"));
    }

    @Test
    void goonDoesNotCatchGooning() {
        // "goon" alone must not fire on "gooning" — that form is its own entry.
        WordMatcher goonOnly = new WordMatcher(List.of("goon"));
        assertFalse(goonOnly.contains("stop gooning"));
        assertTrue(goonOnly.contains("stop goon"));
        assertEquals(Optional.of("gooning"), MATCHER.find("stop gooning"));
    }

    @Test
    void multiWordPhrases() {
        assertEquals(Optional.of("fanum tax"), MATCHER.find("pay the fanum tax"));
        assertEquals(Optional.of("fanum tax"), MATCHER.find("fanum  tax"));
        assertFalse(MATCHER.contains("fanum is here"));
    }

    @Test
    void hyphenatedNumber() {
        assertEquals(Optional.of("6-7"), MATCHER.find("6-7 kid"));
        assertFalse(MATCHER.contains("6-70"));
    }

    @Test
    void normalChatIsClean() {
        assertFalse(MATCHER.contains("hey, want to go mining?"));
        // "67 diamonds" DOES contain 67 as a standalone number — that is
        // the documented trade-off of banning a number. Keep it as a test
        // so the behaviour is explicit, not accidental.
        assertTrue(MATCHER.contains("I need 67 diamonds"));
        assertTrue(MATCHER.contains("sigmas are cool")); // plural still matches
    }

    @Test
    void possessiveStillMatches() {
        assertEquals(Optional.of("diddy"), MATCHER.find("diddy's party"));
    }
}
