package org.wheeloffortune.backend.model;

import lombok.Getter;
import lombok.Setter;

import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

@Getter
public class Puzzle {

    @Setter
    private Long id;

    private final String answer;
    private final String category;
    private final Set<Character> guessedLetters = new HashSet<>();

    public Puzzle(String answer, String category) {
        if (answer == null || answer.isBlank()) {
            throw new IllegalArgumentException("Answer must not be blank.");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category must not be blank.");
        }
        this.answer = answer.trim().toUpperCase(Locale.ROOT);
        this.category = category.trim();
    }

    public Set<Character> getGuessedLetters() {
        return Collections.unmodifiableSet(guessedLetters);
    }

    public int guessLetter(char letter) {
        char guess = Character.toUpperCase(letter);

        if (!Character.isLetter(guess)) {
            throw new IllegalArgumentException("Enter a letter.");
        }
        if (!guessedLetters.add(guess)) {
            throw new IllegalArgumentException("Letter already guessed.");
        }

        return countOccurrences(guess);
    }

    public String getRevealedPuzzle() {
        StringBuilder result = new StringBuilder();

        for (char c : answer.toCharArray()) {
            result.append(isHidden(c) ? '_' : c);
        }

        return result.toString();
    }

    public boolean isSolved() {
        for (char c : answer.toCharArray()) {
            if (isHidden(c)) {
                return false;
            }
        }
        return true;
    }

    private boolean isHidden(char c) {
        return Character.isLetter(c) && !guessedLetters.contains(c);
    }

    private int countOccurrences(char target) {
        int count = 0;
        for (char c : answer.toCharArray()) {
            if (c == target) {
                count++;
            }
        }
        return count;
    }
}