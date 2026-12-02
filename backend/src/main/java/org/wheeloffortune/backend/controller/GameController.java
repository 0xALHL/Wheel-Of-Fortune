package org.wheeloffortune.backend.controller;

import org.springframework.web.bind.annotation.*;
import org.wheeloffortune.backend.service.GameService;
import org.wheeloffortune.backend.service.GameService.*;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "*")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    public record StartGameRequest(
            String firstName1, String lastName1,
            String firstName2, String lastName2,
            String firstName3, String lastName3,
            String answer, String category) {}

    public record LetterRequest(String letter) {}

    public record SolveRequest(String answer) {}

    @PostMapping
    public GameView startGame(@RequestBody StartGameRequest request) {
        return gameService.startGame(
                request.firstName1(), request.lastName1(),
                request.firstName2(), request.lastName2(),
                request.firstName3(), request.lastName3(),
                request.answer(), request.category());
    }

    @GetMapping("/{id}")
    public GameView getGameState(@PathVariable Long id) {
        return gameService.getGameState(id);
    }

    @PostMapping("/{id}/spin")
    public SpinResult spin(@PathVariable Long id) {
        return gameService.spinWheel(id);
    }

    @PostMapping("/{id}/consonant")
    public GuessResult guessConsonant(@PathVariable Long id,
                                      @RequestBody LetterRequest request) {
        return gameService.guessConsonant(id, toChar(request.letter()));
    }

    @PostMapping("/{id}/vowel")
    public GuessResult buyVowel(@PathVariable Long id,
                                @RequestBody LetterRequest request) {
        return gameService.buyVowel(id, toChar(request.letter()));
    }

    @PostMapping("/{id}/solve")
    public SolveResult solve(@PathVariable Long id,
                             @RequestBody SolveRequest request) {
        return gameService.solvePuzzle(id, request.answer());
    }

    private char toChar(String letter) {
        if (letter == null || letter.trim().length() != 1) {
            throw new IllegalArgumentException("Send exactly one letter");
        }
        return letter.trim().charAt(0);
    }
}