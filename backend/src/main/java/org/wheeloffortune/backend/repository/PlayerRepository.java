package org.wheeloffortune.backend.repository;

import org.springframework.stereotype.Repository;
import org.wheeloffortune.backend.model.Player;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class PlayerRepository {

    private final Map<Long, Player> players = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public synchronized Player save(Player player) {
        Objects.requireNonNull(player, "player must not be null");

        if (player.getId() == null) {
            player.setId(idGenerator.getAndIncrement());
        }
        players.put(player.getId(), player);
        return player;
    }

    public Optional<Player> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(players.get(id));
    }

    public List<Player> findAll() {
        return List.copyOf(players.values());
    }

    public void delete(Player player) {
        if (player != null && player.getId() != null) {
            players.remove(player.getId());
        }
    }
}