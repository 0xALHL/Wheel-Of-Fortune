package org.wheeloffortune.backend.service;

import org.springframework.stereotype.Service;
import org.wheeloffortune.backend.model.Puzzle;
import org.wheeloffortune.backend.repository.PuzzleRepository;

import java.util.List;
import java.util.Random;

@Service
public class PuzzleService {

    private final PuzzleRepository repository;
    private final Random random = new Random();

    public PuzzleService(PuzzleRepository repository) {
        this.repository = repository;
    }

    public Puzzle createPuzzle(String answer, String category) {
        if (answer == null || answer.isBlank()
                || category == null || category.isBlank()) {
            throw new IllegalArgumentException(
                    "Answer and category are required"
            );
        }

        return repository.save(new Puzzle(answer, category));
    }

    public List<Puzzle> getAllPuzzles() {
        return repository.findAll();
    }

    public Puzzle getPuzzleById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Puzzle not found"));
    }

    public Puzzle getRandomPuzzle() {
        List<Puzzle> puzzles = repository.findAll();

        if (puzzles.isEmpty()) {
            throw new IllegalStateException("No puzzles available");
        }

        return puzzles.get(random.nextInt(puzzles.size()));
    }

    public void deletePuzzle(Long id) {
        repository.delete(getPuzzleById(id));
    }
}