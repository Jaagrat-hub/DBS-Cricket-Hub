
package com.dbs.cricketclubmanagement.service;

import com.dbs.cricketclubmanagement.entity.CricketMatch;
import com.dbs.cricketclubmanagement.repository.CricketMatchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class CricketMatchService {

    private final CricketMatchRepository matchRepository;

    public CricketMatchService(
            CricketMatchRepository matchRepository) {
        this.matchRepository = matchRepository;
    }

    public List<CricketMatch> getAllMatches() {
        return matchRepository.findAll();
    }

    public CricketMatch getMatchById(Long id) {
        return matchRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Match not found: " + id));
    }

    public CricketMatch saveMatch(CricketMatch match) {
        if (match.getHomeTeam() != null &&
                match.getAwayTeam() != null &&
                match.getHomeTeam().getId().equals(
                        match.getAwayTeam().getId())) {
            throw new IllegalArgumentException(
                    "A team cannot play against itself.");
        }

        return matchRepository.save(match);
    }

    public void deleteMatch(Long id) {
        CricketMatch match = getMatchById(id);
        matchRepository.delete(match);
    }

    @Transactional(readOnly = true)
    public List<CricketMatch> getUpcomingMatchesForTeam(Long teamId) {

        if (teamId == null) {
            return List.of();
        }

        return matchRepository.findUpcomingMatchesForTeam(
                teamId,
                LocalDate.now()
        );
    }
}
