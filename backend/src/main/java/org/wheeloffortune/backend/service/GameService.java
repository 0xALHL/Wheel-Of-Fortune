package org.wheeloffortune.backend.service;

import org.springframework.stereotype.Service;
import org.wheeloffortune.backend.model.*;
import org.wheeloffortune.backend.repository.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GameService {

    private static final int VOWEL_COST = 250;
    private static final int SPECIAL_SEGMENT_VALUE = 500;
    private static final String VOWELS = "AEIOU";

    private final GameRepository gameRepository;
    private final PlayerRepository playerRepository;
    private final PuzzleRepository puzzleRepository;
    private final Round1Repository round1Repository;

    private final Map<Long, GameSession> sessions = new ConcurrentHashMap<>();

    private static class GameSession {
        private final Wheel wheel = new Wheel();
        private int spinValue;
    }

    public GameService(
            GameRepository gameRepository,
            PlayerRepository playerRepository,
            PuzzleRepository puzzleRepository,
            Round1Repository round1Repository) {
        this.gameRepository = gameRepository;
        this.playerRepository = playerRepository;
        this.puzzleRepository = puzzleRepository;
        this.round1Repository = round1Repository;
    }

    public record PlayerView(String name, int roundEarnings, int totalEarnings) {}

    public record GameView(
            Long gameId,
            String currentPlayer,
            int roundEarnings,
            int totalEarnings,
            String revealedPuzzle,
            String category,
            boolean completed,
            String winner,
            List<PlayerView> players) {}

    public record SpinResult(
            int segmentIndex,
            String outcome,
            String currentPlayer,
            String revealedPuzzle) {}

    public record GuessResult(
            boolean correct,
            int occurrences,
            int moneyEarned,
            String revealedPuzzle,
            String currentPlayer,
            boolean completed,
            String winner) {}

    public record SolveResult(
            boolean correct,
            String message,
            String winner,
            int totalEarnings) {}

    public GameView startGame(
            String firstName1, String lastName1,
            String firstName2, String lastName2,
            String firstName3, String lastName3,
            String answer, String category) {

        Player p1 = createPlayer(firstName1, lastName1);
        Player p2 = createPlayer(firstName2, lastName2);
        Player p3 = createPlayer(firstName3, lastName3);

        Puzzle puzzle = puzzleRepository.save(new Puzzle(answer, category));

        Game game = new Game();
        game.startGame(p1, p2, p3, puzzle);
        gameRepository.save(game);
        round1Repository.save(game.getRound1());

        sessions.put(game.getId(), new GameSession());

        return getGameState(game.getId());
    }

    public GameView getGameState(Long gameId) {
        Game game = getGame(gameId);
        Player current = game.getCurrentPlayer();
        Round1 round = game.getRound1();
        Puzzle puzzle = round.getPuzzle();

        List<PlayerView> players = game.getPlayers().stream()
                .map(p -> new PlayerView(
                        p.getFullName(),
                        p.getRoundEarnings(),
                        p.getTotalEarnings()))
                .toList();

        return new GameView(
                gameId,
                current.getFullName(),
                current.getRoundEarnings(),
                current.getTotalEarnings(),
                puzzle.getRevealedPuzzle(),
                puzzle.getCategory(),
                round.isCompleted(),
                round.getWinner() == null ? null : round.getWinner().getFullName(),
                players);
    }

    public SpinResult spinWheel(Long gameId) {
        Game game = getActiveGame(gameId);
        GameSession session = getSession(gameId);

        if (session.spinValue > 0) {
            throw new IllegalStateException("Guess a consonant before spinning again");
        }

        int index = session.wheel.spin();
        String outcome = session.wheel.getOutcome(index);

        if (outcome.startsWith("$")) {
            session.spinValue = parseCash(outcome);
        } else if (outcome.equals(Wheel.BANKRUPT)) {
            game.bankruptCurrentPlayer();
        } else if (outcome.equals(Wheel.LOSE_A_TURN)) {
            game.loseCurrentTurn();
        } else {
            // WILD CARD, PRIZE, MILLION DOLLAR: treated as a flat cash value for now
            session.spinValue = SPECIAL_SEGMENT_VALUE;
        }

        return new SpinResult(
                index,
                outcome,
                game.getCurrentPlayer().getFullName(),
                game.getRound1().getPuzzle().getRevealedPuzzle());
    }

    public GuessResult guessConsonant(Long gameId, char letter) {
        Game game = getActiveGame(gameId);
        GameSession session = getSession(gameId);

        if (session.spinValue <= 0) {
            throw new IllegalStateException("Spin the wheel first");
        }

        char guess = Character.toUpperCase(letter);

        if (!Character.isLetter(guess) || isVowel(guess)) {
            throw new IllegalArgumentException("Choose a consonant");
        }

        Puzzle puzzle = game.getRound1().getPuzzle();
        Player currentPlayer = game.getCurrentPlayer();

        int occurrences = puzzle.guessLetter(guess);
        int earned = session.spinValue * occurrences;
        session.spinValue = 0;
        boolean completed = false;
        String winner = null;

        if (occurrences > 0) {
            currentPlayer.updateRoundEarnings(earned);
            if (puzzle.isSolved()) {
                completeGame(game, session, currentPlayer);
                completed = true;
                winner = currentPlayer.getFullName();
            } else {
                game.loseCurrentTurn();
            }
        } else {
            game.loseCurrentTurn();
        }

        return new GuessResult(
                occurrences > 0,
                occurrences,
                earned,
                puzzle.getRevealedPuzzle(),
                game.getCurrentPlayer().getFullName(),
                completed,
                winner);
    }

    public GuessResult buyVowel(Long gameId, char letter) {
        Game game = getActiveGame(gameId);
        GameSession session = getSession(gameId);

        if (session.spinValue > 0) {
            throw new IllegalStateException("Finish your current spin first");
        }

        char guess = Character.toUpperCase(letter);

        if (!isVowel(guess)) {
            throw new IllegalArgumentException("Choose a vowel");
        }

        Player player = game.getCurrentPlayer();

        if (player.getRoundEarnings() < VOWEL_COST) {
            throw new IllegalStateException("You need $" + VOWEL_COST + " to buy a vowel");
        }

        Puzzle puzzle = game.getRound1().getPuzzle();

        if (puzzle.getGuessedLetters().contains(guess)) {
            throw new IllegalArgumentException("Letter already guessed");
        }

        player.updateRoundEarnings(-VOWEL_COST);
        int occurrences = puzzle.guessLetter(guess);
        boolean completed = false;
        String winner = null;

        if (occurrences == 0) {
            game.loseCurrentTurn();
        } else if (puzzle.isSolved()) {
            completeGame(game, session, player);
            completed = true;
            winner = player.getFullName();
        }

        return new GuessResult(
                occurrences > 0,
                occurrences,
                -VOWEL_COST,
                puzzle.getRevealedPuzzle(),
                game.getCurrentPlayer().getFullName(),
                completed,
                winner);
    }

    public SolveResult solvePuzzle(Long gameId, String answer) {
        Game game = getActiveGame(gameId);
        GameSession session = getSession(gameId);
        Puzzle puzzle = game.getRound1().getPuzzle();

        if (answer == null || !puzzle.getAnswer().equalsIgnoreCase(answer.trim())) {
            session.spinValue = 0;
            game.loseCurrentTurn();

            return new SolveResult(
                    false, "Incorrect solution. Turn passed.", null, 0);
        }

        Player winner = game.getCurrentPlayer();
        completeGame(game, session, winner);

        return new SolveResult(
                true, "Puzzle solved!", winner.getFullName(),
                winner.getTotalEarnings());
    }

    private Player createPlayer(String firstName, String lastName) {
        if (firstName == null || firstName.isBlank()
                || lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("All player names are required");
        }

        return playerRepository.save(new Player(firstName.trim(), lastName.trim()));
    }

    private void completeGame(Game game, GameSession session, Player winner) {
        for (Player player : game.getPlayers()) {
            if (player != winner) {
                player.resetRoundEarnings();
            }
        }
        winner.bankRoundEarnings();
        game.getRound1().completeRound(winner);
        game.endGame();
        sessions.remove(game.getId(), session);
    }

    private int parseCash(String outcome) {
        return Integer.parseInt(outcome.substring(1));
    }

    private boolean isVowel(char c) {
        return VOWELS.indexOf(c) >= 0;
    }

    private Game getGame(Long gameId) {
        return gameRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Game not found"));
    }

    private Game getActiveGame(Long gameId) {
        Game game = getGame(gameId);

        if (!game.isGameActive()) {
            throw new IllegalStateException("Game is not active");
        }

        return game;
    }

    private GameSession getSession(Long gameId) {
        GameSession session = sessions.get(gameId);

        if (session == null) {
            throw new IllegalArgumentException("Game session not found");
        }

        return session;
    }
}
