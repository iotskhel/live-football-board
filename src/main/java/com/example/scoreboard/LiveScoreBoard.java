package com.example.scoreboard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Provides operations for managing a live football scoreboard for FIFA world cup.
 * <p>
 * Matches can be started, updated, finished, and listed in the required display order
 * (by total score descending and, for ties, by most recently started first).
 */
public class LiveScoreBoard {
    private final Map<String, Match> liveMatches = new LinkedHashMap<>();
    private long sequence = 0;

    /**
     * Starts a new live match with an initial score of {@code 0-0}.
     *
     * @param hostTeam the name of the host (home) team
     * @param awayTeam the name of the away team
     * @throws NullPointerException if any team name is {@code null}
     * @throws IllegalArgumentException if a team name is blank, both team names are equal
     *                                  (case-insensitive), or the same match is already started
     */
    public void startMatch(String hostTeam, String awayTeam) {
        validateTeamNames(hostTeam, awayTeam);

        var key = hostTeam.trim().toLowerCase() + "::" + awayTeam.trim().toLowerCase();
        if (liveMatches.containsKey(key)) {
            throw new IllegalArgumentException("Match already started: " + hostTeam + " vs " + awayTeam);
        }

        Match match = new Match(hostTeam.trim(), awayTeam.trim(), sequence++);
        liveMatches.put(key, match);
    }

    /**
     * Updates the score of an existing live match using absolute score values.
     * <p>
     * Exactly one team score must change per call, and that change can only be by one
     * goal ({@code +1} or {@code -1}) relative to the current score.
     *
     * @param hostTeam the name of the host (home) team
     * @param awayTeam the name of the away team
     * @param hostScore the new absolute score for the host team
     * @param awayScore the new absolute score for the away team
     * @throws IllegalArgumentException if the match does not exist, if a provided score is negative,
     *                                  if score changes are invalid, or if both/none of team scores change
     */
    public void updateScore(String hostTeam, String awayTeam, int hostScore, int awayScore) {
        var key = hostTeam.trim().toLowerCase() + "::" + awayTeam.trim().toLowerCase();
        Match match = liveMatches.get(key);
        if (match == null) {
            throw new IllegalArgumentException("Match not found: " + hostTeam + " vs " + awayTeam);
        }

        if (hostScore < 0 || awayScore < 0) {
            throw new IllegalArgumentException("Score cannot be negative");
        }

        int hostDelta = hostScore - match.getHostScore();
        int awayDelta = awayScore - match.getAwayScore();

        validateSingleGoalDelta(hostDelta, "host");
        validateSingleGoalDelta(awayDelta, "away");

        if (hostDelta != 0 && awayDelta != 0) {
            throw new IllegalArgumentException("Only one team score can be changed per call");
        }
        if (hostDelta == 0 && awayDelta == 0) {
            throw new IllegalArgumentException("At least one team score change must be provided");
        }

        if (hostDelta == 1) {
            match.incrementHostScoreByOne();
        } else if (hostDelta == -1) {
            match.decrementHostScoreByOne();
        }

        if (awayDelta == 1) {
            match.incrementAwayScoreByOne();
        } else if (awayDelta == -1) {
            match.decrementAwayScoreByOne();
        }
    }

    /**
     * Finishes an existing match and removes it from the live scoreboard.
     *
     * @param hostTeam the name of the host (home) team
     * @param awayTeam the name of the away team
     * @throws IllegalArgumentException if the specified match does not exist
     */
    public void finishMatch(String hostTeam, String awayTeam) {
        var key = hostTeam.trim().toLowerCase() + "::" + awayTeam.trim().toLowerCase();
        Match removed = liveMatches.remove(key);
        if (removed == null) {
            throw new IllegalArgumentException("Match not found: " + hostTeam + " vs " + awayTeam);
        }
    }

    /**
     * Returns a snapshot of live matches ordered by total score descending.
     * <p>
     * If two matches have the same total score, the most recently started match is listed first.
     *
     * @return ordered list of live matches
     */
    public List<Match> showLiveBoard() {
        List<Match> result = new ArrayList<>(liveMatches.values());
        result.sort(
            Comparator.comparingInt(Match::getTotalScore)
                .reversed()
                .thenComparing(Comparator.comparingLong(Match::getStartSequence).reversed())
        );
        return result;
    }

    private void validateSingleGoalDelta(int delta, String teamType) {
        if (delta < -1 || delta > 1) {
            throw new IllegalArgumentException(teamType + " team score can only change by one goal per call");
        }
    }

    private void validateTeamNames(String hostTeam, String awayTeam) {
        Objects.requireNonNull(hostTeam, "hostTeam cannot be null");
        Objects.requireNonNull(awayTeam, "awayTeam cannot be null");

        if (hostTeam.trim().isEmpty() || awayTeam.trim().isEmpty()) {
            throw new IllegalArgumentException("Team names cannot be blank");
        }
        if (hostTeam.trim().equalsIgnoreCase(awayTeam.trim())) {
            throw new IllegalArgumentException("Host and away teams must be different");
        }
    }
}