
package com.dbs.cricketclubmanagement.repository;

import com.dbs.cricketclubmanagement.entity.CricketMatch;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CricketMatchRepository
        extends JpaRepository<CricketMatch, Long> {

    @EntityGraph(attributePaths = {"homeTeam", "awayTeam"})
    @Query("""
            SELECT m
            FROM CricketMatch m
            WHERE m.matchDate >= :today
              AND UPPER(m.matchStatus) = 'UPCOMING'
              AND (
                    m.homeTeam.id = :teamId
                    OR m.awayTeam.id = :teamId
                  )
            ORDER BY m.matchDate ASC
            """)
    List<CricketMatch> findUpcomingMatchesForTeam(
            @Param("teamId") Long teamId,
            @Param("today") LocalDate today
    );
}
