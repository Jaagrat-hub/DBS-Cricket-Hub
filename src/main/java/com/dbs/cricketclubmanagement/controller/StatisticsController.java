
package com.dbs.cricketclubmanagement.controller;

import com.dbs.cricketclubmanagement.service.StatisticsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping
    public String showStatistics(Model model) {

        model.addAttribute(
                "playerStatistics",
                statisticsService.getAllPlayerStatistics()
        );

        model.addAttribute(
                "topRunScorers",
                statisticsService.getTopRunScorers()
        );

        model.addAttribute(
                "topWicketTakers",
                statisticsService.getTopWicketTakers()
        );

        model.addAttribute(
                "topBattingAverages",
                statisticsService.getTopBattingAverages()
        );

        model.addAttribute(
                "topStrikeRates",
                statisticsService.getTopStrikeRates()
        );

        return "statistics";
    }

    @GetMapping("/player/{id}")
    public String showPlayerStatistics(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
                "statistics",
                statisticsService.getPlayerStatistics(id)
        );

        return "player-statistics";
    }
}
