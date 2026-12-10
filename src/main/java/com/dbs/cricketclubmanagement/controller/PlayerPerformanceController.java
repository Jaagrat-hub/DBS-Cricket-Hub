
package com.dbs.cricketclubmanagement.controller;

import com.dbs.cricketclubmanagement.entity.Player;
import com.dbs.cricketclubmanagement.entity.PlayerPerformance;
import com.dbs.cricketclubmanagement.entity.CricketMatch;
import com.dbs.cricketclubmanagement.service.PlayerPerformanceService;
import com.dbs.cricketclubmanagement.service.PlayerService;
import com.dbs.cricketclubmanagement.service.CricketMatchService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/performances")
public class PlayerPerformanceController {

    private final PlayerPerformanceService performanceService;
    private final PlayerService playerService;
    private final CricketMatchService matchService;

    public PlayerPerformanceController(
            PlayerPerformanceService performanceService,
            PlayerService playerService,
            CricketMatchService matchService) {
        this.performanceService = performanceService;
        this.playerService = playerService;
        this.matchService = matchService;
    }

    @GetMapping
    public String listPerformances(Model model) {
        model.addAttribute(
                "performances",
                performanceService.getAllPerformances()
        );
        return "performances";
    }

    @GetMapping("/new")
    public String showPerformanceForm(Model model) {
        model.addAttribute("performance", new PlayerPerformance());
        loadFormData(model);
        return "performance-form";
    }

    @PostMapping
    public String savePerformance(
            @Valid @ModelAttribute("performance")
            PlayerPerformance performance,
            BindingResult result,
            @RequestParam Long playerId,
            @RequestParam Long matchId,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            loadFormData(model);
            return "performance-form";
        }

        try {
            Player player = playerService.getPlayerById(playerId);
            CricketMatch match = matchService.getMatchById(matchId);

            performance.setPlayer(player);
            performance.setCricketMatch(match);

            performanceService.savePerformance(performance);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Player performance recorded successfully!"
            );

            return "redirect:/performances";

        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            loadFormData(model);
            return "performance-form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editPerformance(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
                "performance",
                performanceService.getPerformanceById(id)
        );

        loadFormData(model);
        return "performance-form";
    }

    @PostMapping("/{id}/delete")
    public String deletePerformance(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        performanceService.deletePerformance(id);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Performance deleted successfully!"
        );

        return "redirect:/performances";
    }

    private void loadFormData(Model model) {
        model.addAttribute("players", playerService.getAllPlayers());
        model.addAttribute("matches", matchService.getAllMatches());
    }
}
