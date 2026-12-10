
package com.dbs.cricketclubmanagement.service;

import com.dbs.cricketclubmanagement.entity.AppUser;
import com.dbs.cricketclubmanagement.entity.Player;
import com.dbs.cricketclubmanagement.entity.PlayerRegistration;
import com.dbs.cricketclubmanagement.repository.AppUserRepository;
import com.dbs.cricketclubmanagement.repository.PlayerRegistrationRepository;
import com.dbs.cricketclubmanagement.repository.PlayerRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlayerRegistrationService {

    private final PlayerRegistrationRepository registrationRepository;
    private final PlayerRepository playerRepository;
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PlayerRegistrationService(
            PlayerRegistrationRepository registrationRepository,
            PlayerRepository playerRepository,
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.registrationRepository = registrationRepository;
        this.playerRepository = playerRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public PlayerRegistration submitRegistration(PlayerRegistration registration) {

        String email = registration.getEmail().trim().toLowerCase();

        if (playerRepository.existsByEmail(email)
                || userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "An account or player with this email already exists.");
        }

        if (registrationRepository.existsByEmailAndStatus(email, "PENDING")) {
            throw new IllegalArgumentException(
                    "A registration with this email is already pending.");
        }

        registration.setEmail(email);
        registration.setStatus("PENDING");

        return registrationRepository.save(registration);
    }

    public List<PlayerRegistration> getPendingRegistrations() {
        return registrationRepository
                .findByStatusOrderBySubmittedAtDesc("PENDING");
    }

    public List<PlayerRegistration> getAllRegistrations() {
        return registrationRepository.findAll();
    }

    public PlayerRegistration getRegistrationById(Long id) {
        return registrationRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Registration not found."));
    }

    @Transactional
    public void approveRegistration(
            Long registrationId,
            String username,
            String temporaryPassword) {

        PlayerRegistration registration = getRegistrationById(registrationId);

        if (!"PENDING".equals(registration.getStatus())) {
            throw new IllegalArgumentException(
                    "This application has already been processed.");
        }

        String email = registration.getEmail().trim().toLowerCase();
        username = username.trim();

        if (username.isBlank() || temporaryPassword == null
                || temporaryPassword.length() < 8) {
            throw new IllegalArgumentException(
                    "Enter a username and a password of at least 8 characters.");
        }

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "This username is already taken.");
        }

        if (userRepository.existsByEmail(email)
                || playerRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "A player or account with this email already exists.");
        }

        Player player = new Player();
        player.setFullName(registration.getFullName());
        player.setEmail(email);
        player.setPhone(registration.getPhone());
        player.setPlayingRole(registration.getPlayingRole());
        player.setBattingStyle(registration.getBattingStyle());
        player.setBowlingStyle(registration.getBowlingStyle());

        playerRepository.save(player);

        AppUser user = new AppUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(temporaryPassword));
        user.setRole("PLAYER");
        user.setPlayer(player);

        userRepository.save(user);

        registration.setStatus("APPROVED");
        registrationRepository.save(registration);
    }

    @Transactional
    public void rejectRegistration(Long registrationId) {

        PlayerRegistration registration = getRegistrationById(registrationId);

        if (!"PENDING".equals(registration.getStatus())) {
            throw new IllegalArgumentException(
                    "This application has already been processed.");
        }

        registration.setStatus("REJECTED");
        registrationRepository.save(registration);
    }
}
