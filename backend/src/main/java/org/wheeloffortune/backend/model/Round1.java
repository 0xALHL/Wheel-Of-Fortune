package org.wheeloffortune.backend.model;

import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Getter
public class Round1 {

    @Setter
    private Long id;

    private final Puzzle puzzle;
    private boolean completed;
    private Player winner;

    public Round1(Puzzle puzzle) {
        this.puzzle = Objects.requireNonNull(puzzle, "puzzle must not be null");
        this.completed = false;
    }

    public void completeRound(Player winner) {
        if (completed) {
            throw new IllegalStateException("Round is already completed.");
        }
        this.winner = Objects.requireNonNull(winner, "winner must not be null");
        this.completed = true;
    }
}