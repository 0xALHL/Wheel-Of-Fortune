package org.wheeloffortune.backend.model;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Getter
public class Game {

    private static final int REQUIRED_PLAYERS = 3;

    @Setter
    private Long id;

    private final List<Player> players = new ArrayList<>();
    private int currentPlayerIndex;
    private Round1 round1;
    private boolean gameActive;

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public Player getCurrentPlayer() {
        requireGameStarted();
        return players.get(currentPlayerIndex);
    }

    public void startGame(Player p1, Player p2, Player p3, Puzzle puzzle) {
        startGame(List.of(p1, p2, p3), puzzle);
    }

    public void startGame(List<Player> newPlayers, Puzzle puzzle) {
        Objects.requireNonNull(newPlayers, "players must not be null");
        Objects.requireNonNull(puzzle, "puzzle must not be null");
        if (newPlayers.size() != REQUIRED_PLAYERS) {
            throw new IllegalArgumentException(
                    "A game needs exactly " + REQUIRED_PLAYERS + " players");
        }

        players.clear();
        players.addAll(newPlayers);
        currentPlayerIndex = 0;
        round1 = new Round1(puzzle);
        gameActive = true;
    }

    public void nextPlayer() {
        requireActiveGame();
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
    }

    public void bankruptCurrentPlayer() {
        requireActiveGame();
        getCurrentPlayer().resetRoundEarnings();
        nextPlayer();
    }

    public void loseCurrentTurn() {
        nextPlayer();
    }

    public void endGame() {
        gameActive = false;
    }

    private void requireActiveGame() {
        if (!gameActive) {
            throw new IllegalStateException("Game has not been started");
        }
    }

    private void requireGameStarted() {
        if (round1 == null || players.size() != REQUIRED_PLAYERS) {
            throw new IllegalStateException("Game has not been started");
        }
    }
}
