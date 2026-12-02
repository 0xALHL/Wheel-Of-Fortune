package org.wheeloffortune.backend.repository;

import org.springframework.stereotype.Repository;
import org.wheeloffortune.backend.model.Puzzle;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class PuzzleRepository {

    private final Map<Long, Puzzle> puzzles = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public synchronized Puzzle save(Puzzle puzzle) {
        Objects.requireNonNull(puzzle, "puzzle must not be null");

        if (puzzle.getId() == null) {
            puzzle.setId(idGenerator.getAndIncrement());
        }
        puzzles.put(puzzle.getId(), puzzle);
        return puzzle;
    }

    public Optional<Puzzle> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(puzzles.get(id));
    }

    public List<Puzzle> findAll() {
        return List.copyOf(puzzles.values());
    }

    public void delete(Puzzle puzzle) {
        if (puzzle != null && puzzle.getId() != null) {
            puzzles.remove(puzzle.getId());
        }
    }
}