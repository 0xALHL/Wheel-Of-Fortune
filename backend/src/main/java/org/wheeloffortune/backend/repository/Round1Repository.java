package org.wheeloffortune.backend.repository;

import org.springframework.stereotype.Repository;
import org.wheeloffortune.backend.model.Round1;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class Round1Repository {

    private final Map<Long, Round1> rounds = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public synchronized Round1 save(Round1 round) {
        Objects.requireNonNull(round, "round must not be null");

        if (round.getId() == null) {
            round.setId(idGenerator.getAndIncrement());
        }
        rounds.put(round.getId(), round);
        return round;
    }

    public Optional<Round1> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(rounds.get(id));
    }
}