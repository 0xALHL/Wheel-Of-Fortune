package org.wheeloffortune.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.wheeloffortune.backend.model.Puzzle;
import org.wheeloffortune.backend.model.Round1;
import org.wheeloffortune.backend.service.PlayerService;
import org.wheeloffortune.backend.service.PuzzleService;
import org.wheeloffortune.backend.service.Round1Service;

@RestController
@RequestMapping("/api/rounds")
@CrossOrigin(origins = "*")
public class Round1Controller {

    private final Round1Service roundService;
    private final PuzzleService puzzleService;
    private final PlayerService playerService;

    public Round1Controller(Round1Service roundService,
                            PuzzleService puzzleService,
                            PlayerService playerService) {
        this.roundService = roundService;
        this.puzzleService = puzzleService;
        this.playerService = playerService;
    }

    public record CreateRoundRequest(Long puzzleId) {}

    public record CompleteRoundRequest(Long winnerId) {}

    // Deliberately has no answer field
    public record RoundView(Long id, boolean completed, String winner,
                            String category, String revealedPuzzle) {}

    private RoundView toView(Round1 round) {
        Puzzle puzzle = round.getPuzzle();
        String winnerName = round.getWinner() == null
                ? null
                : round.getWinner().getFullName();

        return new RoundView(
                round.getId(),
                round.isCompleted(),
                winnerName,
                puzzle.getCategory(),
                puzzle.getRevealedPuzzle());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoundView createRound(@RequestBody CreateRoundRequest request) {
        Puzzle puzzle = puzzleService.getPuzzleById(request.puzzleId());
        return toView(roundService.createRound(puzzle));
    }

    @GetMapping("/{id}")
    public RoundView getRound(@PathVariable Long id) {
        return toView(roundService.getRoundById(id));
    }

    @PostMapping("/{id}/complete")
    public RoundView completeRound(@PathVariable Long id,
                                   @RequestBody CompleteRoundRequest request) {
        return toView(roundService.completeRound(
                id, playerService.getPlayerById(request.winnerId())));
    }
}