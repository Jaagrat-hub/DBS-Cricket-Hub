
package com.dbs.cricketclubmanagement.controller;

import com.dbs.cricketclubmanagement.entity.Team;
import com.dbs.cricketclubmanagement.entity.Player;
import com.dbs.cricketclubmanagement.service.TeamService;
import com.dbs.cricketclubmanagement.service.PlayerService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TeamController {

    private final TeamService teamService;
    private final PlayerService playerService;

    public TeamController(TeamService teamService,
                          PlayerService playerService) {
        this.teamService = teamService;
        this.playerService = playerService;
    }

    // Display all teams
    @GetMapping("/teams")
    public String listTeams(Model model) {
        model.addAttribute("teams", teamService.getAllTeams());
        return "teams";
    }

    // Display team registration form
    @GetMapping("/teams/new")
    public String newTeam(Model model) {
        model.addAttribute("team", new Team());
        return "team-form";
    }

    // Save team
    @PostMapping("/teams")
    public String saveTeam(@ModelAttribute Team team,
                           RedirectAttributes redirectAttributes) {
        teamService.saveTeam(team);
        redirectAttributes.addFlashAttribute(
                "successMessage", "Team saved successfully!");
        return "redirect:/teams";
    }

    // Edit team
    @GetMapping("/teams/{id}/edit")
    public String editTeam(@PathVariable Long id, Model model) {
        model.addAttribute("team", teamService.getTeamById(id));
        return "team-form";
    }

    // Delete team
    @PostMapping("/teams/{id}/delete")
    public String deleteTeam(@PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        try {
            teamService.deleteTeam(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Team deleted successfully!");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", ex.getMessage());
        }

        return "redirect:/teams";
    }

    // Display team player assignment page
    @GetMapping("/teams/{id}/players")
    public String managePlayers(@PathVariable Long id, Model model) {
        Team team = teamService.getTeamById(id);

        model.addAttribute("team", team);
        model.addAttribute("players", playerService.getAllPlayers());

        return "team-players";
    }

    // Assign player to team
    @PostMapping("/teams/{teamId}/players/{playerId}")
    public String assignPlayer(@PathVariable Long teamId,
                               @PathVariable Long playerId,
                               RedirectAttributes redirectAttributes) {

        Team team = teamService.getTeamById(teamId);
        Player player = playerService.getPlayerById(playerId);

        player.setTeam(team);
        playerService.savePlayer(player);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Player assigned successfully!");

        return "redirect:/teams/" + teamId + "/players";
    }

    // Remove player from team
    @PostMapping("/teams/{teamId}/players/{playerId}/remove")
    public String removePlayer(@PathVariable Long teamId,
                               @PathVariable Long playerId) {

        Player player = playerService.getPlayerById(playerId);

        if (player.getTeam() != null &&
                player.getTeam().getId().equals(teamId)) {
            player.setTeam(null);
            playerService.savePlayer(player);
        }

        return "redirect:/teams/" + teamId + "/players";
    }
}
