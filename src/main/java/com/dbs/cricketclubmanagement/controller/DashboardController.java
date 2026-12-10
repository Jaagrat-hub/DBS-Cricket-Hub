
package com.dbs.cricketclubmanagement.controller;

import com.dbs.cricketclubmanagement.entity.AppUser;
import com.dbs.cricketclubmanagement.repository.AppUserRepository;
import com.dbs.cricketclubmanagement.service.CricketMatchService;
import com.dbs.cricketclubmanagement.service.PlayerPerformanceService;
import com.dbs.cricketclubmanagement.service.StatisticsService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final AppUserRepository userRepository;
    private final StatisticsService statisticsService;
    private final CricketMatchService cricketMatchService;
    private final PlayerPerformanceService playerPerformanceService;

    public DashboardController(
            AppUserRepository userRepository,
            StatisticsService statisticsService,
            CricketMatchService cricketMatchService,
            PlayerPerformanceService playerPerformanceService) {

        this.userRepository = userRepository;
        this.statisticsService = statisticsService;
        this.cricketMatchService = cricketMatchService;
        this.playerPerformanceService = playerPerformanceService;
    }

    // Admin dashboard
    @GetMapping("/admin/dashboard")
    public String adminDashboard(
            Authentication authentication,
            Model model) {

        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", "ADMIN");

        return "admin-dashboard";
    }

    // Coach dashboard
    @GetMapping("/coach/dashboard")
    public String coachDashboard(
            Authentication authentication,
            Model model) {

        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", "COACH");

        return "coach-dashboard";
    }

    // Player dashboard
    @GetMapping("/player/dashboard")
    public String playerDashboard(
            Authentication authentication,
            Model model) {

        AppUser user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Logged-in user account was not found."
                        ));

        model.addAttribute("username", user.getUsername());
        model.addAttribute("role", user.getRole());

        if (user.getPlayer() != null) {

            model.addAttribute("player", user.getPlayer());

            Long playerId = user.getPlayer().getId();

            // Player statistics
            model.addAttribute(
                    "statistics",
                    statisticsService.getPlayerStatistics(playerId)
            );

            // Upcoming team matches
            if (user.getPlayer().getTeam() != null) {

                Long teamId = user.getPlayer().getTeam().getId();

                model.addAttribute(
                        "upcomingMatches",
                        cricketMatchService.getUpcomingMatchesForTeam(teamId)
                );

            } else {
                model.addAttribute("upcomingMatches", List.of());
            }

            // Player match history
            model.addAttribute(
                    "matchHistory",
                    playerPerformanceService.getPlayerMatchHistory(playerId)
            );

            model.addAttribute("playerLinked", true);

        } else {

            model.addAttribute("playerLinked", false);
            model.addAttribute("upcomingMatches", List.of());
            model.addAttribute("matchHistory", List.of());
        }

        return "player-dashboard";
    }
}
