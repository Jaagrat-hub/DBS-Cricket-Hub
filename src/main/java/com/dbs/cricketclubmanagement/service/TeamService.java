
package com.dbs.cricketclubmanagement.service;

import com.dbs.cricketclubmanagement.entity.Team;
import com.dbs.cricketclubmanagement.repository.TeamRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeamService {

    private final TeamRepository teamRepository;

    public TeamService(TeamRepository teamRepository) {
        this.teamRepository = teamRepository;
    }

    // Get all teams
    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    // Get team by ID
    public Team getTeamById(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Team not found with ID: " + id));
    }

    // Create or update team
    public Team saveTeam(Team team) {
        return teamRepository.save(team);
    }

    // Delete team
    public void deleteTeam(Long id) {
        Team team = getTeamById(id);

        if (!team.getPlayers().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete a team that has players assigned. Reassign or remove its players first."
            );
        }

        teamRepository.delete(team);
    }
}
