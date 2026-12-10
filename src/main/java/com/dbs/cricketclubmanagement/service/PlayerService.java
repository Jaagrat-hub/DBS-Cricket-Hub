
package com.dbs.cricketclubmanagement.service;

import com.dbs.cricketclubmanagement.entity.AppUser;
import com.dbs.cricketclubmanagement.entity.Player;
import com.dbs.cricketclubmanagement.repository.AppUserRepository;
import com.dbs.cricketclubmanagement.repository.PlayerRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public PlayerService(
            PlayerRepository playerRepository,
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder) {

        this.playerRepository = playerRepository;
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Player> getAllPlayers() {
        return playerRepository.findAll();
    }

    public Player getPlayerById(Long id) {
        return playerRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Player not found"));
    }

    public boolean hasLoginAccount(Long playerId) {
        return appUserRepository.findByPlayer_Id(playerId).isPresent();
    }

    public Player savePlayer(Player player) {
        return playerRepository.save(player);
    }

    @Transactional
    public Player savePlayerWithAccount(
            Player player,
            String username,
            String temporaryPassword) {

        boolean isNewPlayer = player.getId() == null;

        Player savedPlayer;

        if (isNewPlayer) {
            if (playerRepository.existsByEmail(player.getEmail())) {
                throw new IllegalArgumentException(
                        "A player with this email already exists.");
            }

            savedPlayer = playerRepository.save(player);

        } else {
            savedPlayer = getPlayerById(player.getId());

            savedPlayer.setFullName(player.getFullName());
            savedPlayer.setEmail(player.getEmail());
            savedPlayer.setPhone(player.getPhone());
            savedPlayer.setPlayingRole(player.getPlayingRole());
            savedPlayer.setBattingStyle(player.getBattingStyle());
            savedPlayer.setBowlingStyle(player.getBowlingStyle());

            savedPlayer = playerRepository.save(savedPlayer);
        }

        // Do not create another account if this player already has one.
        if (hasLoginAccount(savedPlayer.getId())) {
            return savedPlayer;
        }

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                    "Please enter a username for this player's login account.");
        }

        if (temporaryPassword == null || temporaryPassword.length() < 8) {
            throw new IllegalArgumentException(
                    "Temporary password must contain at least 8 characters.");
        }

        username = username.trim();

        if (appUserRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "This username is already taken. Please choose another.");
        }

        if (appUserRepository.existsByEmail(savedPlayer.getEmail())) {
            throw new IllegalArgumentException(
                    "An account with this player's email already exists.");
        }

        AppUser user = new AppUser();

        user.setUsername(username);
        user.setEmail(savedPlayer.getEmail());
        user.setPassword(passwordEncoder.encode(temporaryPassword));
        user.setRole("PLAYER");
        user.setPlayer(savedPlayer);

        appUserRepository.save(user);

        return savedPlayer;
    }

    public void deletePlayer(Long id) {
        playerRepository.deleteById(id);
    }
}
