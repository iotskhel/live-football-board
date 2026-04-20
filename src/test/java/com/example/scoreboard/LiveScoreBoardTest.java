package com.example.scoreboard;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LiveScoreBoardTest {

    @Test
    void startMatch_shouldCreateMatchWithZeroZeroScore() {
        LiveScoreBoard board = new LiveScoreBoard();

        board.startMatch("Poland", "Georgia");

        List<Match> matches = board.showLiveBoard();
        assertEquals(1, matches.size());
        Match match = matches.get(0);
        assertEquals("Poland", match.getHostTeam());
        assertEquals("Georgia", match.getAwayTeam());
        assertEquals(0, match.getHostScore());
        assertEquals(0, match.getAwayScore());
    }

    @Test
    void startMatch_shouldThrowForDuplicateMatch() {
        LiveScoreBoard board = new LiveScoreBoard();
        board.startMatch("Poland", "Georgia");

        assertThrows(IllegalArgumentException.class, () -> board.startMatch("Poland", "Georgia"));
    }

    @Test
    void startMatch_shouldThrowWhenTeamNameIsBlank() {
        LiveScoreBoard board = new LiveScoreBoard();

        assertThrows(IllegalArgumentException.class, () -> board.startMatch(" ", "Georgia"));
        assertThrows(IllegalArgumentException.class, () -> board.startMatch("Poland", "  "));
    }

    @Test
    void startMatch_shouldThrowWhenHostAndAwayTeamsAreSame() {
        LiveScoreBoard board = new LiveScoreBoard();

        assertThrows(IllegalArgumentException.class, () -> board.startMatch("Poland", "Poland"));
        assertThrows(IllegalArgumentException.class, () -> board.startMatch("Poland", "poland"));
    }

    @Test
    void updateScore_shouldUpdateHostByOne() {
        LiveScoreBoard board = new LiveScoreBoard();
        board.startMatch("Poland", "Georgia");

        board.updateScore("Poland", "Georgia", 1, 0);

        Match match = board.showLiveBoard().get(0);
        assertEquals(1, match.getHostScore());
        assertEquals(0, match.getAwayScore());
    }

    @Test
    void updateScore_shouldUpdateAwayByOne() {
        LiveScoreBoard board = new LiveScoreBoard();
        board.startMatch("Poland", "Georgia");

        board.updateScore("Poland", "Georgia", 0, 1);

        Match match = board.showLiveBoard().get(0);
        assertEquals(0, match.getHostScore());
        assertEquals(1, match.getAwayScore());
    }

    @Test
    void updateScore_shouldThrowIfIncrementByTwo() {
        LiveScoreBoard board = new LiveScoreBoard();
        board.startMatch("Poland", "Georgia");

        assertThrows(IllegalArgumentException.class,
            () -> board.updateScore("Poland", "Georgia", 2, 0));
    }

    @Test
    void updateScore_shouldThrowIfBothTeamsUpdatedInOneCall() {
        LiveScoreBoard board = new LiveScoreBoard();
        board.startMatch("Poland", "Georgia");

        assertThrows(IllegalArgumentException.class,
            () -> board.updateScore("Poland", "Georgia", 1, 1));
    }

    @Test
    void updateScore_shouldAllowVarStyleDecreaseByOne() {
        LiveScoreBoard board = new LiveScoreBoard();
        board.startMatch("Poland", "Georgia");
        board.updateScore("Poland", "Georgia", 1, 0);

        board.updateScore("Poland", "Georgia", 0, 0);

        Match match = board.showLiveBoard().get(0);
        assertEquals(0, match.getHostScore());
        assertEquals(0, match.getAwayScore());
    }

    @Test
    void updateScore_shouldThrowWhenDecreaseGoesBelowZero() {
        LiveScoreBoard board = new LiveScoreBoard();
        board.startMatch("Poland", "Georgia");

        assertThrows(IllegalArgumentException.class,
            () -> board.updateScore("Poland", "Georgia", -1, 0));
    }

    @Test
    void updateScore_shouldThrowIfDecreaseByTwo() {
        LiveScoreBoard board = new LiveScoreBoard();
        board.startMatch("Poland", "Georgia");

        assertThrows(IllegalArgumentException.class,
            () -> board.updateScore("Poland", "Georgia", -2, 0));
    }

    @Test
    void updateScore_shouldAcceptAbsoluteScores() {
        LiveScoreBoard board = new LiveScoreBoard();
        board.startMatch("A", "B");

        board.updateScore("A", "B", 1, 0);
        board.updateScore("A", "B", 1, 1);

        Match match = board.showLiveBoard().get(0);
        assertEquals(1, match.getHostScore());
        assertEquals(1, match.getAwayScore());
    }

    @Test
    void finishMatch_shouldRemoveMatch() {
        LiveScoreBoard board = new LiveScoreBoard();
        board.startMatch("Poland", "Georgia");

        board.finishMatch("Poland", "Georgia");

        assertEquals(0, board.showLiveBoard().size());
    }

    @Test
    void finishMatch_shouldThrowWhenMatchDoesNotExist() {
        LiveScoreBoard board = new LiveScoreBoard();

        assertThrows(IllegalArgumentException.class,
            () -> board.finishMatch("Poland", "Georgia"));
    }

    @Test
    void showLiveBoard_shouldOrderByTotalScoreDescending_thenMostRecentFirstForTies() {
        LiveScoreBoard board = new LiveScoreBoard();

        board.startMatch("Poland", "Georgia");
        board.startMatch("Spain", "Brazil");
        board.startMatch("Germany", "France");

        board.updateScore("Poland", "Georgia", 1, 0); // 1-0
        board.updateScore("Poland", "Georgia", 1, 1); // 1-1 total 2

        board.updateScore("Spain", "Brazil", 1, 0); // 1-0
        board.updateScore("Spain", "Brazil", 2, 0); // 2-0 total 2

        board.updateScore("Germany", "France", 1, 0); // 1-0 total 1

        List<Match> ordered = board.showLiveBoard();
        assertEquals("Spain", ordered.get(0).getHostTeam());
        assertEquals("Poland", ordered.get(1).getHostTeam());
        assertEquals("Germany", ordered.get(2).getHostTeam());
    }
}