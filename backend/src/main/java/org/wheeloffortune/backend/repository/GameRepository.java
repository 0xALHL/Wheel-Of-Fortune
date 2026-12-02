package org.wheeloffortune.backend.repository;

import org.springframework.stereotype.Repository;
import org.wheeloffortune.backend.model.Game;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class GameRepository {

    private final Map<Long, Game> games = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public synchronized Game save(Game game) {
        Objects.requireNonNull(game, "game must not be null");

        if (game.getId() == null) {
            game.setId(idGenerator.getAndIncrement());
        }
        games.put(game.getId(), game);
        return game;
    }

    public Optional<Game> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(games.get(id));
    }

    public void delete(Long id) {
        if (id != null) {
            games.remove(id);
        }
    }
}