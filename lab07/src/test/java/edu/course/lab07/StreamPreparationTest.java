package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StreamPreparationTest {
    @Test
    void sortsUppercaseWordsWithoutChangingInput() {
        List<String> words = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> original = new ArrayList<>(words);

        List<String> result = new StreamPreparation().sortedUppercaseWords(words);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(original, words);
    }

    @Test
    void handlesEmptyListAndWordsOfEqualLength() {
        StreamPreparation preparation = new StreamPreparation();

        assertEquals(List.of(), preparation.sortedUppercaseWords(List.of()));
        assertEquals(List.of("A", "CAT", "DOG"),
                preparation.sortedUppercaseWords(List.of("dog", "a", "cat", "")));
    }
}
