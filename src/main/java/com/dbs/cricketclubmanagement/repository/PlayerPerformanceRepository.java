
package com.dbs.cricketclubmanagement.repository;

import com.dbs.cricketclubmanagement.entity.PlayerPerformance;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlayerPerformanceRepository
        extends JpaRepository<PlayerPerformance, Long> {

    // Get all performances for a player
    List<PlayerPerformance> findByPlayerId(Long playerId);

    // Get a player's match history, newest match first
    @EntityGraph(attributePaths = {
            "cricketMatch",
            "cricketMatch.homeTeam",
            "cricketMatch.awayTeam"
    })
    List<PlayerPerformance> findByPlayerIdOrderByCricketMatchMatchDateDesc(
            Long playerId
    );

    // Get performances for a particular match
    List<PlayerPerformance> findByCricketMatchId(Long matchId);

    // Check whether a player already has a performance recorded for a match
    boolean existsByPlayerIdAndCricketMatchId(
            Long playerId,
            Long matchId
    );
}
