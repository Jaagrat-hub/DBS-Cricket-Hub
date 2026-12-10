
package com.dbs.cricketclubmanagement.dto;

import com.dbs.cricketclubmanagement.entity.Player;

public class PlayerStatistics {

    private Player player;

    private long matchesPlayed;
    private long inningsPlayed;
    private long timesDismissed;

    private long totalRuns;
    private long totalBallsFaced;
    private long totalWickets;
    private long totalBallsBowled;
    private long totalRunsConceded;

    private long totalCatches;
    private long totalRunOuts;
    private long totalStumpings;
    private long totalFours;
    private long totalSixes;

    public PlayerStatistics(Player player) {
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public long getMatchesPlayed() {
        return matchesPlayed;
    }

    public long getInningsPlayed() {
        return inningsPlayed;
    }

    public long getTimesDismissed() {
        return timesDismissed;
    }

    public long getTotalRuns() {
        return totalRuns;
    }

    public long getTotalBallsFaced() {
        return totalBallsFaced;
    }

    public long getTotalWickets() {
        return totalWickets;
    }

    public long getTotalBallsBowled() {
        return totalBallsBowled;
    }

    public long getTotalRunsConceded() {
        return totalRunsConceded;
    }

    public long getTotalCatches() {
        return totalCatches;
    }

    public long getTotalRunOuts() {
        return totalRunOuts;
    }

    public long getTotalStumpings() {
        return totalStumpings;
    }

    public long getTotalFours() {
        return totalFours;
    }

    public long getTotalSixes() {
        return totalSixes;
    }

    public void addPerformance(
            int runs,
            int ballsFaced,
            int wickets,
            int ballsBowled,
            int runsConceded,
            int catches,
            int runOuts,
            int stumpings,
            int fours,
            int sixes,
            boolean notOut) {

        matchesPlayed++;
        inningsPlayed++;

        if (!notOut) {
            timesDismissed++;
        }

        totalRuns += runs;
        totalBallsFaced += ballsFaced;
        totalWickets += wickets;
        totalBallsBowled += ballsBowled;
        totalRunsConceded += runsConceded;
        totalCatches += catches;
        totalRunOuts += runOuts;
        totalStumpings += stumpings;
        totalFours += fours;
        totalSixes += sixes;
    }

    public double getBattingAverage() {
        if (timesDismissed == 0) {
            return 0.0;
        }

        return (double) totalRuns / timesDismissed;
    }

    public double getStrikeRate() {
        if (totalBallsFaced == 0) {
            return 0.0;
        }

        return (double) totalRuns / totalBallsFaced * 100;
    }

    public double getBowlingEconomy() {
        if (totalBallsBowled == 0) {
            return 0.0;
        }

        return (double) totalRunsConceded * 6 / totalBallsBowled;
    }

    public String getOversBowled() {
        return (totalBallsBowled / 6)
                + "." + (totalBallsBowled % 6);
    }
}
