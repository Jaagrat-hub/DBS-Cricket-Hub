
package com.dbs.cricketclubmanagement.service;

import com.dbs.cricketclubmanagement.dto.PlayerStatistics;
import com.dbs.cricketclubmanagement.entity.Player;
import com.dbs.cricketclubmanagement.entity.PlayerPerformance;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class StatisticsService {

    private final PlayerService playerService;
    private final PlayerPerformanceService performanceService;

    public StatisticsService(
            PlayerService playerService,
            PlayerPerformanceService performanceService) {

        this.playerService = playerService;
        this.performanceService = performanceService;
    }

    public List<PlayerStatistics> getAllPlayerStatistics() {

        Map<Long, PlayerStatistics> statisticsMap =
                new LinkedHashMap<>();

        List<Player> players = playerService.getAllPlayers();

        for (Player player : players) {
            statisticsMap.put(
                    player.getId(),
                    new PlayerStatistics(player)
            );
        }

        List<PlayerPerformance> performances =
                performanceService.getAllPerformances();

        for (PlayerPerformance performance : performances) {

            Long playerId = performance.getPlayer().getId();

            PlayerStatistics statistics =
                    statisticsMap.get(playerId);

            if (statistics != null) {
                statistics.addPerformance(
                        performance.getRuns(),
                        performance.getBallsFaced(),
                        performance.getWickets(),
                        performance.getBallsBowled(),
                        performance.getRunsConceded(),
                        performance.getCatches(),
                        performance.getRunOuts(),
                        performance.getStumpings(),
                        performance.getFours(),
                        performance.getSixes(),
                        performance.isNotOut()
                );

            }
        }

        return new ArrayList<>(statisticsMap.values());
    }

    public List<PlayerStatistics> getTopRunScorers() {

        List<PlayerStatistics> statistics =
                getAllPlayerStatistics();

        statistics.sort(
                Comparator.comparingLong(
                        PlayerStatistics::getTotalRuns
                ).reversed()
        );

        return statistics;
    }

    public List<PlayerStatistics> getTopWicketTakers() {

        List<PlayerStatistics> statistics =
                getAllPlayerStatistics();

        statistics.sort(
                Comparator.comparingLong(
                        PlayerStatistics::getTotalWickets
                ).reversed()
        );

        return statistics;
    }

    public List<PlayerStatistics> getTopBattingAverages() {

        List<PlayerStatistics> statistics =
                getAllPlayerStatistics();

        statistics.sort(
                Comparator.comparingDouble(
                        PlayerStatistics::getBattingAverage
                ).reversed()
        );

        return statistics;
    }

    public List<PlayerStatistics> getTopStrikeRates() {

        List<PlayerStatistics> statistics =
                getAllPlayerStatistics();

        statistics.sort(
                Comparator.comparingDouble(
                        PlayerStatistics::getStrikeRate
                ).reversed()
        );

        return statistics;
    }

    public PlayerStatistics getPlayerStatistics(Long playerId) {

        return getAllPlayerStatistics()
                .stream()
                .filter(statistics ->
                        statistics.getPlayer().getId().equals(playerId))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException(
                                "Player statistics not found."
                        ));
    }
}
