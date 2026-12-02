package org.wheeloffortune.backend.service;

import org.springframework.stereotype.Service;
import org.wheeloffortune.backend.model.Player;
import org.wheeloffortune.backend.repository.PlayerRepository;

import java.util.List;

@Service
public class PlayerService {

    private final PlayerRepository repository;

    public PlayerService(PlayerRepository repository) {
        this.repository = repository;
    }

    public Player createPlayer(String firstName, String lastName) {
        if (firstName == null || firstName.isBlank()
                || lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Player names are required");
        }

        return repository.save(new Player(firstName.trim(), lastName.trim()));
    }

    public List<Player> getAllPlayers() {
        return repository.findAll();
    }

    public Player getPlayerById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Player not found"));
    }

    public void deletePlayer(Long id) {
        Player player = getPlayerById(id);
        repository.delete(player);
    }
}