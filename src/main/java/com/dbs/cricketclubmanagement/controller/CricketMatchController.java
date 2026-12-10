
package com.dbs.cricketclubmanagement.controller;

import com.dbs.cricketclubmanagement.entity.CricketMatch;
import com.dbs.cricketclubmanagement.entity.Team;
import com.dbs.cricketclubmanagement.service.CricketMatchService;
import com.dbs.cricketclubmanagement.service.TeamService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CricketMatchController {

    private final CricketMatchService matchService;
    private final TeamService teamService;

    public CricketMatchController(
            CricketMatchService matchService,
            TeamService teamService) {
        this.matchService = matchService;
        this.teamService = teamService;
    }

    @GetMapping("/matches")
    public String listMatches(Model model) {
        model.addAttribute("matches", matchService.getAllMatches());
        return "matches";
    }

    @GetMapping("/matches/new")
    public String newMatch(Model model) {
        model.addAttribute("match", new CricketMatch());
        model.addAttribute("teams", teamService.getAllTeams());
        return "match-form";
    }

    @PostMapping("/matches")
    public String saveMatch(
            @Valid @ModelAttribute("match") CricketMatch match,
            BindingResult result,
            @RequestParam Long homeTeamId,
            @RequestParam Long awayTeamId,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors() || homeTeamId.equals(awayTeamId)) {
            model.addAttribute("teams", teamService.getAllTeams());

            if (homeTeamId.equals(awayTeamId)) {
                model.addAttribute("teamError",
                        "Please select two different teams.");
            }

            return "match-form";
        }

        Team homeTeam = teamService.getTeamById(homeTeamId);
        Team awayTeam = teamService.getTeamById(awayTeamId);

        match.setHomeTeam(homeTeam);
        match.setAwayTeam(awayTeam);
        match.setMatchStatus("UPCOMING");

        matchService.saveMatch(match);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Match scheduled successfully!");

        return "redirect:/matches";
    }

    @GetMapping("/matches/{id}/result")
    public String resultForm(@PathVariable Long id, Model model) {

        CricketMatch match = matchService.getMatchById(id);

        model.addAttribute("match", match);

        return "match-result-form";
    }

    @PostMapping("/matches/{id}/result")
    public String saveResult(
            @PathVariable Long id,
            @RequestParam String homeScore,
            @RequestParam String awayScore,
            @RequestParam String winner,
            @RequestParam String result,
            RedirectAttributes redirectAttributes) {

        CricketMatch match = matchService.getMatchById(id);

        if (winner.equals(match.getHomeTeam().getTeamName())
                || winner.equals(match.getAwayTeam().getTeamName())
                || winner.equals("Draw")) {

            match.setHomeScore(homeScore);
            match.setAwayScore(awayScore);
            match.setWinner(winner);
            match.setResult(result);
            match.setMatchStatus("COMPLETED");

            matchService.saveMatch(match);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Match result recorded successfully!");

        } else {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Invalid winning team selected.");
        }

        return "redirect:/matches";
    }

    @PostMapping("/matches/{id}/delete")
    public String deleteMatch(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        matchService.deleteMatch(id);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Match deleted successfully!");

        return "redirect:/matches";
    }
}
