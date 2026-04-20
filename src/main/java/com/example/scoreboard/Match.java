package com.example.scoreboard;

import java.util.Objects;

/**
 * Represents a live football match.
 */
public final class Match {
    private final String hostTeam;
    private final String awayTeam;
    private final long startSequence;
    private int hostScore;
    private int awayScore;

    Match(String hostTeam, String awayTeam, long startSequence) {
        this.hostTeam = Objects.requireNonNull(hostTeam, "hostTeam cannot be null");
        this.awayTeam = Objects.requireNonNull(awayTeam, "awayTeam cannot be null");
        this.startSequence = startSequence;
        this.hostScore = 0;
        this.awayScore = 0;
    }

    public String getHostTeam() {
        return hostTeam;
    }

    public String getAwayTeam() {
        return awayTeam;
    }

    public int getHostScore() {
        return hostScore;
    }

    public int getAwayScore() {
        return awayScore;
    }

    long getStartSequence() {
        return startSequence;
    }

    int getTotalScore() {
        return hostScore + awayScore;
    }

    void incrementHostScoreByOne() {
        hostScore += 1;
    }

    void incrementAwayScoreByOne() {
        awayScore += 1;
    }

    void decrementHostScoreByOne() {
        hostScore -= 1;
    }

    void decrementAwayScoreByOne() {
        awayScore -= 1;
    }

    @Override
    public String toString() {
        return hostTeam + " " + awayTeam + " " + hostScore + "-" + awayScore;
    }
}