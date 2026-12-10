
package com.dbs.cricketclubmanagement.controller;

import com.dbs.cricketclubmanagement.entity.Player;
import com.dbs.cricketclubmanagement.service.PlayerService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping("/players")
    public String listPlayers(Model model) {
        model.addAttribute("players", playerService.getAllPlayers());
        return "players";
    }

    @GetMapping("/players/new")
    public String newPlayer(Model model) {
        model.addAttribute("player", new Player());
        model.addAttribute("hasLoginAccount", false);
        return "player-form";
    }

    @PostMapping("/players")
    public String savePlayer(
            @Valid @ModelAttribute("player") Player player,
            BindingResult result,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String temporaryPassword,
            Model model) {

        boolean hasLoginAccount = player.getId() != null
                && playerService.hasLoginAccount(player.getId());

        model.addAttribute("hasLoginAccount", hasLoginAccount);

        if (result.hasErrors()) {
            return "player-form";
        }

        try {
            playerService.savePlayerWithAccount(
                    player,
                    username,
                    temporaryPassword
            );

            return "redirect:/players";

        } catch (IllegalArgumentException exception) {

            model.addAttribute("accountError", exception.getMessage());
            return "player-form";
        }
    }

    @GetMapping("/players/{id}/edit")
    public String editPlayer(
            @PathVariable Long id,
            Model model) {

        model.addAttribute("player", playerService.getPlayerById(id));
        model.addAttribute("hasLoginAccount",
                playerService.hasLoginAccount(id));

        return "player-form";
    }

    @PostMapping("/players/{id}/delete")
    public String deletePlayer(@PathVariable Long id) {
        playerService.deletePlayer(id);
        return "redirect:/players";
    }
}
