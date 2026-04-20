# Live Football Scoreboard (Java Library)

This project is implemented as a **Java library** (JAR), not an executable application.

## Implemented Features

- `startMatch(String hostTeam, String awayTeam)`
  - starts a new live match
  - creates match with initial score `0-0`
- `updateScore(String hostTeam, String awayTeam, int hostScore, int awayScore)`
  - accepts **absolute scores** (not deltas)
  - only one team score may change per call, and only by one goal (`+1` or `-1` vs current state)
  - throws `IllegalArgumentException` for invalid updates (e.g. jump by 2, both teams changed at once, unchanged score, or negative score)
- `finishMatch(String hostTeam, String awayTeam)`
  - finishes and removes match from live data structure
- `showLiveBoard()`
  - returns all live matches ordered by:
    1. total score (descending)

## Project Structure

- `src/main/java/com/example/scoreboard/LiveScoreBoard.java` – main public API
- `src/main/java/com/example/scoreboard/Match.java` – match model
- `src/test/java/com/example/scoreboard/LiveScoreBoardTest.java` – unit tests

## Usage Example

```java
LiveScoreBoard board = new LiveScoreBoard();

board.startMatch("Team A", "Team B");
board.updateScore("Team A", "Team B", 1, 0);

List<Match> live = board.showLiveBoard();
// Team A Team B 1-0

board.finishMatch("Team A", "Team B");
```

## Running Tests

From project root:

```bash
mvn test
```

All public methods are covered by unit tests, including happy-path and validation/error scenarios.

## Assumptions

1. **Single-goal updates per call**
   - The library accepts absolute scores and allows only one-goal change per call relative to current score.
   - Jumping by two in a single call is treated as invalid and results in an exception.
   - If two goals must be reflected quickly, the update method should be called twice with consecutive absolute scores.

2. **Score correction support (e.g., VAR decisions)**
   - The library supports one-goal decrease to correct a score when a goal is canceled (e.g., `1-0` to `0-0`).
   - Score values are protected from going below zero.

3. **Data structure simplicity over optimization**
   - The number of simultaneously live matches is expected to be small (e.g., around 16 in world cup tyrnament).
   - Because of this small scale, straightforward in-memory storage and sorting are sufficient and efficient.