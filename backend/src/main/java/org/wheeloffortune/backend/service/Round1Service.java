package org.wheeloffortune.backend.service;

import org.springframework.stereotype.Service;
import org.wheeloffortune.backend.model.Player;
import org.wheeloffortune.backend.model.Puzzle;
import org.wheeloffortune.backend.model.Round1;
import org.wheeloffortune.backend.repository.Round1Repository;

@Service
public class Round1Service {

    private final Round1Repository repository;

    public Round1Service(Round1Repository repository) {
        this.repository = repository;
    }

    public Round1 createRound(Puzzle puzzle) {
        if (puzzle == null) {
            throw new IllegalArgumentException("Puzzle is required");
        }

        return repository.save(new Round1(puzzle));
    }

    public Round1 getRoundById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Round not found"));
    }

    public Round1 completeRound(Long id, Player winner) {
        if (winner == null) {
            throw new IllegalArgumentException("Winner is required");
        }

        Round1 round = getRoundById(id);
        round.completeRound(winner);
        return repository.save(round);
    }
}