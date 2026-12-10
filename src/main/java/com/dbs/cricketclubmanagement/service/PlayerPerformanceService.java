
package com.dbs.cricketclubmanagement.service;

import com.dbs.cricketclubmanagement.entity.PlayerPerformance;
import com.dbs.cricketclubmanagement.repository.PlayerPerformanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PlayerPerformanceService {

    private final PlayerPerformanceRepository performanceRepository;

    public PlayerPerformanceService(
            PlayerPerformanceRepository performanceRepository) {
        this.performanceRepository = performanceRepository;
    }

    public List<PlayerPerformance> getAllPerformances() {
        return performanceRepository.findAll();
    }

    public PlayerPerformance getPerformanceById(Long id) {
        return performanceRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Performance not found with ID: " + id
                        ));
    }

    public List<PlayerPerformance> getPerformancesByPlayer(Long playerId) {
        return performanceRepository.findByPlayerId(playerId);
    }

    // Player dashboard match history
    @Transactional(readOnly = true)
    public List<PlayerPerformance> getPlayerMatchHistory(Long playerId) {
        if (playerId == null) {
            return List.of();
        }

        return performanceRepository
                .findByPlayerIdOrderByCricketMatchMatchDateDesc(playerId);
    }

    public List<PlayerPerformance> getPerformancesByMatch(Long matchId) {
        return performanceRepository.findByCricketMatchId(matchId);
    }

    public PlayerPerformance savePerformance(
            PlayerPerformance performance) {

        if (performance.getPlayer() == null
                || performance.getCricketMatch() == null) {
            throw new IllegalArgumentException(
                    "A player and a match must be selected."
            );
        }

        if (performance.getRuns() < 0
                || performance.getBallsFaced() < 0
                || performance.getWickets() < 0
                || performance.getBallsBowled() < 0
                || performance.getRunsConceded() < 0
                || performance.getCatches() < 0
                || performance.getRunOuts() < 0
                || performance.getStumpings() < 0
                || performance.getFours() < 0
                || performance.getSixes() < 0) {

            throw new IllegalArgumentException(
                    "Performance values cannot be negative."
            );
        }

        Long playerId = performance.getPlayer().getId();
        Long matchId = performance.getCricketMatch().getId();

        boolean duplicateExists =
                performanceRepository
                        .existsByPlayerIdAndCricketMatchId(
                                playerId,
                                matchId
                        );

        if (duplicateExists && performance.getId() == null) {
            throw new IllegalArgumentException(
                    "This player's performance has already been recorded for this match."
            );
        }

        if (performance.getFours() * 4
                + performance.getSixes() * 6
                > performance.getRuns()) {

            throw new IllegalArgumentException(
                    "Runs from fours and sixes cannot exceed total runs."
            );
        }

        return performanceRepository.save(performance);
    }

    public void deletePerformance(Long id) {
        PlayerPerformance performance = getPerformanceById(id);
        performanceRepository.delete(performance);
    }
}
