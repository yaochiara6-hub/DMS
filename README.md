Fix gameplay direction, spawning, and victory bugs

- Blocked immediate reversals in all four directions.
- Made the rainbow power-up reachable.
- Kept coin and obstacle spawns within free board cells.
- Corrected obstacle-based win scoring and refreshed the win/game-over state.
- Added six JUnit tests for direction, power-up selection, scoring, and grid placement.
- Fixed the Maven Wrapper distribution URL.

Tests: .\mvnw.cmd -B test (6 passed)
