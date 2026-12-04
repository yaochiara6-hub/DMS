# Snake Game

A JavaFX Snake game maintained and extended for the COMP2042 Software Maintenance coursework. Use the arrow keys to collect coins and avoid collisions on a 20 × 20 board.

## GitHub

- [Personal coursework repository](https://github.com/yaochiara6-hub/DMS)
- [Version 1.3 movement refactor](https://github.com/yaochiara6-hub/DMS/tree/refactor/snake-movement)
- [Version 1.2 branch](https://github.com/yaochiara6-hub/DMS/tree/version-1.2)
- [Original course starter repository](https://github.com/kooitt/CW2026)

## Compilation instructions

The project was built and run on Windows with **JDK 25**. You can check your Java installation with `java -version`. The Maven Wrapper downloads Maven and the project dependencies on its first run.

1. In GitHub Desktop, select the **refactor/snake-movement** branch for version 1.3 and open a terminal in the project folder. For a fresh checkout from PowerShell, use:

   ~~~powershell
   git clone --branch refactor/snake-movement https://github.com/yaochiara6-hub/DMS.git
   cd DMS
   ~~~

2. Compile the project:

   ~~~powershell
   .\mvnw.cmd -B compile
   ~~~

3. Launch the game:

   ~~~powershell
   .\mvnw.cmd javafx:run
   ~~~

Select **Classic** or **Maze** and click **Start**. Press an arrow key to start moving. Use **P** to pause and an arrow key to resume. Press **Tab** to restart the current level or **Esc** to return to the menu.

## Changes by branch

### Version 1.0 — Gameplay fixes

The gameplay fixes were first committed on [version-1.0](https://github.com/yaochiara6-hub/DMS/tree/version-1.0) in commit [874c6e1](https://github.com/yaochiara6-hub/DMS/commit/874c6e18e03cf524b5fb5808774b2c5e90ca8032). Version 1.1 carried them forward and documented them.

### Version 1.1 — Gameplay fixes and regression tests

The following notes are from the [version 1.1 README](https://github.com/yaochiara6-hub/DMS/blob/version-1.1/README.md).

- Blocked immediate reversals in all four directions.
- Made the rainbow power-up reachable.
- Kept coin and obstacle spawns within free board cells.
- Corrected obstacle-based win scoring and refreshed the win/game-over state.
- Added six JUnit tests for direction, power-up selection, scoring, and grid placement.
- Fixed the Maven Wrapper distribution URL.

Tests: .\mvnw.cmd -B test (6 passed)

### Version 1.2 — Playable levels

- Added a level selector to the start menu. **Classic** keeps the original fill-the-board goal. **Maze** adds a fixed wall layout and a goal of collecting **10 coins**.
- Displayed the selected level and its goal during play. Maze shows how many coins have been collected separately from the points score.
- Made **Tab** restart the selected level with its starting layout, zero points and zero coins. Maze keeps the same walls each time.
- Kept the silver coin that creates random obstacles exclusive to Classic so Maze's walls stay fixed.
- Added four JUnit tests for the Maze win condition, Classic's reset behavior, obstacle restoration, and maze connectivity.

![Maze victory screen showing YOU WON, 10 of 10 coins, and a score of 50](docs/images/maze-victory.png)

*Maze victory after collecting the tenth coin.*

![Classic board at 105 points with black obstacles and a blue coin](docs/images/silver-coin-obstacles.png)

*The black squares in Classic show the obstacles added by the silver coin. The blue coin is the pickup currently on the board.*

### Version 1.3 — Snake movement refactor

- Replaced four repeated movement paths with one step that calculates the destination, handles wrapping, checks collisions, and updates the snake after a valid move.
- Moved the sprites into `GameView` so `Snake` can be tested without starting JavaFX. The view draws turns from neighboring cells, and `GameController` translates arrow keys and applies coin effects.
- Checked collisions at the destination after an edge wrap. Rejected moves preserve the last valid head and body positions.
- Allowed moves into a tail cell when the tail is leaving it. A collected coin retains the tail and grows the snake by one segment.
- Added deterministic JUnit coverage for movement, collision, and growth.

### Version 1.3.1 — Visible build version

- Show the version in the window title and below the score in Classic and Maze, so test runs can be tied to the build being played.
- Use the Maven project version as the source for both labels. Select `version-1.3.1` in GitHub Desktop and reopen the game to test this build.

### Version 1.3.2 — Smoother movement

- Draw intermediate positions between grid steps on JavaFX animation pulses, with the same movement speed, scoring, and collision rules.
- Preload and share coin artwork before play and cache rotated snake sprites so these images are ready during a pickup.
- Use occupied-cell lookups when placing new coins and obstacles.
- Passed 22 JUnit tests. JavaFX checks verified intermediate positions, coin pickup at the grid boundary, buffered turns, edge wrapping, and Maze victory and reset.

The manual Maze playtest ends with **10/10 coins** and **YOU WON!**. [Watch the 31-second version 1.3.2 playtest (MP4)](docs/playtests/version-1.3.2-maze.mp4)

### Version 1.4 — Playtest of the new visuals

- Add a dark teal background, a subtle grid, and bevelled wall tiles for both levels.
- Redraw the emerald snake with a tapered tail and a connected body outline to close the visible gap on turns.
- Update the menus, score panel, and round result overlays to match the board. Remove the white backing around the cached coin artwork.

All 22 JUnit tests passed. JavaFX checks opened both levels and confirmed the v1.4 label, Maze victory at ten coins, and Tab restarting Maze with the original walls and a fresh score. The tail stayed connected in three sampled frames of a turn.

The Maze playtest screenshots show the new artwork at the start of a round and the redesigned victory screen after collecting all 10 coins and scoring 80 points.

![Snake Game v1.4 at the start of a Maze round, showing the dark grid, bevelled walls, and redesigned snake](docs/playtests/v1.4-maze.png)

![Maze victory in v1.4 with the YOU WON! overlay, 10 out of 10 coins, and a score of 80](docs/playtests/v1.4-maze-victory.png)

### Version 1.4.1 — UV-mapped snake

The new snake has gold-edged diamond scales and a matching shield marking on its head. Its body spans 78% of a grid cell at full width. The renderer maps a repeating skin texture along the snake (U) and across its width (V). This lets the scales bend around corners and narrow toward the tail. The [skin texture](src/main/resources/resources/views/res/snake-skin.png) was created with OpenAI’s image generator.

All 22 JUnit tests passed. JavaFX frame comparisons checked that the scales move with the snake, stay aligned over a pickup or a turn, and reappear in the same position on the opposite board edge during wrapping.

### Version 1.4.2 — Choose your artwork

#### Added

- Added separate **Snake**, **Walls**, and **Floor** selectors with a live preview on the main menu. There are 27 combinations across the three selectors, available in Classic and Maze.
- Added **Pixel** and **Coral bands** snakes, **Brick** and **Hedge** walls, and **Checkerboard** and **Dot paper** floors alongside Jade scales, Slate, and Teal grid.

#### Changed

- The selected artwork carries into the game and stays selected when pressing **Tab** to restart. **Esc** returns to the menu to try another combination.
- The game ships smaller coin images with transparency already applied and a smaller window icon. In three local runs per version, median coin image initialization fell from about 0.88 seconds in 1.4.1 to 0.11 seconds in 1.4.2.
- The floor and walls are drawn on a separate layer that refreshes when the board scale or wall layout changes. A silver coin can still trigger a repaint when it adds walls.

#### Screenshots

**Jade scales, Slate walls, and Teal grid**

![Version 1.4.2 menu preview in Maze with Jade scales, Slate walls, and Teal grid selected](docs/playtests/v1.4.2-jade-slate-teal.png)

**Coral bands, Brick walls, and Checkerboard**

![Version 1.4.2 menu preview in Maze with Coral bands, Brick walls, and Checkerboard selected](docs/playtests/v1.4.2-coral-brick-checkerboard.png)

#### Verification

All 22 JUnit tests passed. JavaFX checks opened all 27 combinations in Maze and verified that the preview and board reflected the selections. Tab kept the selected artwork and reset the score.

## Implemented and working properly

The JUnit suite covers direction changes, power-up selection, grid placement, scoring, level rules, and snake movement. Run it from the project folder:

~~~powershell
.\mvnw.cmd -B test
~~~

Version 1.3 passed **20 JUnit tests**, including 10 new movement tests. Automated JavaFX checks opened both levels, verified a Maze wall collision, and exercised Maze victory after 10 controlled pickups followed by a Tab reset.

| Manual check on version 1.2 | Observed result |
| --- | --- |
| Select Classic and start playing | Classic opened and play continued to a score of 140. |
| Select Maze and collect 10 coins | Movement stopped after the tenth coin and **YOU WON!** appeared. |
| Press Tab in Maze | The score and coin count reset while the original walls stayed in place. |

## Implemented but not working properly

During a manual playtest of version 1.3, the player noticed a brief pause just before the snake collected a coin and a low frame rate during play. No frame rate measurement was recorded, and the cause remains unconfirmed.

The version 1.3.2 playtest showed a gap underneath the join between the tail and the adjacent body segment during turns. Version 1.4 draws the tail and body as a continuous shape at that join.

![Close-up from the Maze playtest showing a triangular gap at the tail-to-body join during a turn](docs/playtests/v1.3.2-tail-body-gap-close-up.png)

[Full game frame at 0:00.90](docs/playtests/v1.3.2-tail-body-gap-frame.png)

The earlier Classic manual check covered normal play up to 140 points. Its full-board win condition remains unverified by manual play.

## Features not implemented

The game has two independently playable levels. Players switch levels from the start menu. Automatic progression between levels is outside the project scope.

## New Java classes

| Branch | Class | Purpose |
| --- | --- | --- |
| 1.0, carried into 1.1 | [GridPositionPicker.java](src/main/java/com/comp2042/GridPositionPicker.java) | Finds valid, unoccupied board cells for coins and obstacles. |
| 1.0, carried into 1.1 | [GameRulesTest.java](src/test/java/com/comp2042/GameRulesTest.java) and [GridPositionPickerTest.java](src/test/java/com/comp2042/GridPositionPickerTest.java) | Cover controls, power-up selection, scoring, and available cells. |
| 1.2 | [Level.java](src/main/java/com/comp2042/Level.java) | Defines each level's name, coin goal, and starting walls. |
| 1.2 | [LevelTest.java](src/test/java/com/comp2042/LevelTest.java) | Covers level goals, reset behavior, and maze connectivity. |
| 1.3 | [Direction.java](src/main/java/com/comp2042/Direction.java) | Defines the four board directions, their coordinate offsets, and which directions are opposite. |
| 1.3 | [SnakeMovementTest.java](src/test/java/com/comp2042/SnakeMovementTest.java) | Exercises movement and collisions using deterministic board positions. |
| 1.4 | [BoardArtwork.java](src/main/java/com/comp2042/BoardArtwork.java) | Draws the grid and wall tiles on the game canvas. |
| 1.4 | [SnakeArtwork.java](src/main/java/com/comp2042/SnakeArtwork.java) | Draws the connected snake outline as it moves, turns, and wraps. |

## Modified Java classes

| Class | Changes and rationale |
| --- | --- |
| [Coin.java](src/main/java/com/comp2042/Coin.java) | Chooses from available cells to avoid overlapping the snake or an obstacle and to prevent an endless search for a free cell. |
| [Obstacle.java](src/main/java/com/comp2042/Obstacle.java) | Keeps obstacle positions in bounds and unique. Restores the selected level's starting walls on reset. |
| [Game.java](src/main/java/com/comp2042/Game.java) | Accounts for obstacles in Classic's win target, sets a fixed target for Maze, and restores the starting target on restart. |
| [Snake.java](src/main/java/com/comp2042/Snake.java) | Calculates each move, checks the destination, and updates the head and body together. Keeps movement independent of the JavaFX renderer. |
| [GameController.java](src/main/java/com/comp2042/GameController.java) | Filters direction changes, ticks the movement model, applies coin effects and scoring, and restores the selected level on Tab. |
| [MainMenuController.java](src/main/java/com/comp2042/MainMenuController.java) | Reads the selected level, initializes its walls, and creates the standalone movement model before spawning the first coin. |
| [GameView.java](src/main/java/com/comp2042/GameView.java) | Draws the board, coin, and snake and displays the level, goal, and Maze coin progress. |

## Unexpected problems

- The original Maven Wrapper URL pointed to a missing distribution. Updating it to a specific Maven release made compilation and testing possible.
- The old restart order created a coin before clearing the previous round's obstacles. Version 1.2 restores the selected level's layout before placing the snake and first coin, so Maze begins with the same walls after Tab.
- The old movement code checked obstacles before wrapping. Version 1.3 finds the actual landing cell first, including when the blue coin enables wrapping.
