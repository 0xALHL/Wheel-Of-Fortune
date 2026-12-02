package org.wheeloffortune.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.wheeloffortune.backend.model.Puzzle;
import org.wheeloffortune.backend.service.PuzzleService;

import java.util.List;

@RestController
@RequestMapping("/api/puzzles")
@CrossOrigin(origins = "*")
public class PuzzleController {

    private final PuzzleService puzzleService;

    public PuzzleController(PuzzleService puzzleService) {
        this.puzzleService = puzzleService;
    }

    public record CreatePuzzleRequest(String answer, String category) {}

    // Deliberately has no answer field
    public record PuzzleView(Long id, String category, String revealedPuzzle) {}

    private PuzzleView toView(Puzzle p) {
        return new PuzzleView(p.getId(), p.getCategory(), p.getRevealedPuzzle());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PuzzleView createPuzzle(@RequestBody CreatePuzzleRequest request) {
        return toView(puzzleService.createPuzzle(request.answer(), request.category()));
    }

    @GetMapping
    public List<PuzzleView> getAllPuzzles() {
        return puzzleService.getAllPuzzles().stream().map(this::toView).toList();
    }

    @GetMapping("/random")
    public PuzzleView getRandomPuzzle() {
        return toView(puzzleService.getRandomPuzzle());
    }

    @GetMapping("/{id}")
    public PuzzleView getPuzzle(@PathVariable Long id) {
        return toView(puzzleService.getPuzzleById(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePuzzle(@PathVariable Long id) {
        puzzleService.deletePuzzle(id);
    }
}