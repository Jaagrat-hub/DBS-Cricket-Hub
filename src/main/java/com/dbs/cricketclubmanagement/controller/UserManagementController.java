
package com.dbs.cricketclubmanagement.controller;

import com.dbs.cricketclubmanagement.entity.AppUser;
import com.dbs.cricketclubmanagement.entity.Player;
import com.dbs.cricketclubmanagement.repository.AppUserRepository;
import com.dbs.cricketclubmanagement.service.PlayerService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
public class UserManagementController {

    private final AppUserRepository userRepository;
    private final PlayerService playerService;

    public UserManagementController(
            AppUserRepository userRepository,
            PlayerService playerService) {

        this.userRepository = userRepository;
        this.playerService = playerService;
    }

    // Display all user accounts
    @GetMapping
    public String listUsers(Model model) {

        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("players", playerService.getAllPlayers());

        return "user-management";
    }

    // Assign an existing player profile to a login account
    @PostMapping("/{userId}/link-player")
    public String linkPlayer(
            @PathVariable Long userId,
            @RequestParam Long playerId,
            RedirectAttributes redirectAttributes) {

        AppUser user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User account not found."));

        if (!"PLAYER".equals(user.getRole())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Only PLAYER accounts can be assigned a player profile."
            );

            return "redirect:/admin/users";
        }

        boolean alreadyLinked = userRepository.findAll().stream()
                .anyMatch(existing ->
                        existing.getPlayer() != null
                                && existing.getPlayer().getId().equals(playerId)
                                && !existing.getId().equals(userId)
                );

        if (alreadyLinked) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "This player profile is already assigned to another account."
            );

            return "redirect:/admin/users";
        }

        Player player = playerService.getPlayerById(playerId);

        user.setPlayer(player);
        userRepository.save(user);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Player profile successfully assigned."
        );

        return "redirect:/admin/users";
    }

    // Remove the connection without deleting either record
    @PostMapping("/{userId}/unlink-player")
    public String unlinkPlayer(
            @PathVariable Long userId,
            RedirectAttributes redirectAttributes) {

        AppUser user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User account not found."));

        if (!"PLAYER".equals(user.getRole())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Only PLAYER accounts can have a player connection removed."
            );

            return "redirect:/admin/users";
        }

        if (user.getPlayer() == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "This account does not currently have a player profile assigned."
            );

            return "redirect:/admin/users";
        }

        user.setPlayer(null);
        userRepository.save(user);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Player connection successfully removed. The login account and player profile remain unchanged."
        );

        return "redirect:/admin/users";
    }
}
