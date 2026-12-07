# Snake Game

A JavaFX Snake game maintained and extended for the COMP2042 Software Maintenance coursework. Use the arrow keys to collect coins and avoid collisions on a 20 × 20 board.

## GitHub

- [Personal coursework repository](https://github.com/yaochiara6-hub/DMS)
- [Version 1.3 movement refactor](https://github.com/yaochiara6-hub/DMS/tree/Version-1.3)
- [Version 1.2 branch](https://github.com/yaochiara6-hub/DMS/tree/version-1.2)
- [Original course starter repository](https://github.com/kooitt/CW2026)

## Compilation instructions

Use **JDK 25** with `java` on your PATH. Check the version with `java -version`. The Maven Wrapper downloads Maven, JavaFX, and the test dependencies on its first run.

1. Open a PowerShell terminal in the extracted project folder, where `pom.xml` is located. To clone the GitHub version instead, run these commands.

   ~~~powershell
   git clone --branch main https://github.com/yaochiara6-hub/DMS.git
   cd DMS
   ~~~

2. Compile and package the project.

   ~~~powershell
   .\mvnw.cmd -B clean package
   ~~~

3. Launch the packaged game.

   ~~~powershell
   java -jar target\snake-javafx.jar
   ~~~

   For development, run `.\mvnw.cmd javafx:run` from the project folder.

Choose a level and click **Start**. Press an arrow key to start moving. Use **P** to pause and an arrow key to resume. Press **Tab** to restart the current level or **Esc** to return to the menu.

Use **F11** to switch between fullscreen and windowed mode. The **How to Play** button on the main menu lists the controls, coin effects, and goals for all three modes.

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

### Version 1.4.3 — Maintenance

- Extract pickup rules from the game controller into [CoinEffect](src/main/java/com/comp2042/CoinEffect.java). The controller still schedules movement and selects the next coin. Each effect handles the rule for its pickup, so score, temporary speed and wrapping, and Classic's silver-coin walls can be tested without starting JavaFX.
- Return a snapshot with copied wall coordinates from [Obstacle](src/main/java/com/comp2042/Obstacle.java). The board layer reads a new snapshot when the layout or scale changes. [GameView](src/main/java/com/comp2042/GameView.java) owns the canvases and result overlays, including their fullscreen styling.
- Remove unused bonus-score code, the unused sound reference and asset, old snake sprites, and model color properties left over from earlier rendering code.

**When a coin type matters.** When spawning a coin, [GameController](src/main/java/com/comp2042/GameController.java) maps the random roll to a kind. The silver coin is eligible only in Classic while there are no walls. The new coin carries its own rule, since different kinds award different points or change the round in different ways.

**Where the effect runs.** [Snake.move](src/main/java/com/comp2042/Snake.java) confirms that the snake reached the coin. The controller then calls [Coin.collect](src/main/java/com/comp2042/Coin.java), which delegates to [CoinEffect](src/main/java/com/comp2042/CoinEffect.java). The effect clears the previous temporary bonus, applies the current rule and points, and returns the movement rate. The controller updates the pickup count and checks for victory before spawning the next coin. Separating these steps lets tests exercise the pickup rules without running the animation.

All 30 JUnit tests passed. The [pickup tests](src/test/java/com/comp2042/CoinEffectTest.java) cover scoring, speed and wrapping expiry, and silver wall placement and score targets. The [obstacle tests](src/test/java/com/comp2042/ObstacleTest.java) cover snapshot isolation, wall limits, and redraw invalidation.

### Version 1.5.0 — Sprint Maze and Classic regression fixes

- **Sprint Maze** asks the player to collect five coins in 120 successful moves on a distinct wall layout. The HUD shows the remaining moves. The fifth coin can win on the last move. Running out of moves with fewer than five coins ends the round. Pause keeps the budget, and Tab resets it along with the score and map.
- **Classic silver walls** now pass a connectivity check before placement. A seeded regression reproduces a formerly isolated empty cell and verifies that every open cell remains connected to the snake's head by ordinary grid moves.
- **Classic final pickup** now has a desktop regression test. It exercises a full board through the real keyboard and animation loop and checks the victory overlay, stopped movement and Tab reset.

All 38 tests passed with the desktop tests enabled. The Sprint checks cover the last allowed move, pause, exhaustion, and reset. JavaFX also opened all three levels through the menu and verified that the move counter appears only in Sprint Maze.

### Version 1.5.1 — Play guide and endless Maze

- **How to Play** opens a scrollable English guide from the main menu. It explains movement, the three modes, all five coin types, and keyboard controls. The live preview responds to the separate Snake, Walls, and Floor selectors. [Guide layout](https://github.com/yaochiara6-hub/DMS/blob/1fc9fcfe164fa3d9e1afce5b2654d68259fe8b9a/src/main/resources/resources/views/HowToPlay.fxml)
- **Maze** is now an endless survival mode on the fixed wall layout. Coins award points and grow the snake. The HUD shows the score, and a collision ends the round. When every open cell is occupied, the game continues without spawning another coin. [Game rules](https://github.com/yaochiara6-hub/DMS/blob/1fc9fcfe164fa3d9e1afce5b2654d68259fe8b9a/src/main/java/com/comp2042/Game.java)
- **Keyboard controls** are easier to find and use. A loss displays **Tab to RESTART** and **Esc to EXIT**. **F11** toggles fullscreen on key release, which avoids repeated toggles when held. [Game view](https://github.com/yaochiara6-hub/DMS/blob/1fc9fcfe164fa3d9e1afce5b2654d68259fe8b9a/src/main/java/com/comp2042/GameView.java) · [Game controller](https://github.com/yaochiara6-hub/DMS/blob/1fc9fcfe164fa3d9e1afce5b2654d68259fe8b9a/src/main/java/com/comp2042/GameController.java)

All 44 tests passed with JavaFX desktop testing enabled. The Maze tests exercise the tenth and eleventh pickups, the score display, Tab reset, and a full board. The desktop suite also covers the guide and loss overlays. [Maze survival tests](https://github.com/yaochiara6-hub/DMS/blob/1fc9fcfe164fa3d9e1afce5b2654d68259fe8b9a/src/test/java/com/comp2042/MazeSurvivalUiTest.java)

## Implemented and working properly

- **Classic** uses a board-filling goal. Silver coins can add walls, adjusting the goal while keeping open cells connected.
- **Maze** is an endless survival mode with fixed walls and a score display. Each pickup adds points and grows the snake.
- **Sprint Maze** uses a separate maze layout and gives the player 120 moves to collect five coins. The HUD shows progress and remaining moves.
- **Appearance and help** offer independent snake, wall, and floor styles with a live preview, plus the **How to Play** guide, pause and restart controls, and fullscreen switching.
- **Packaged launch** uses a plain Java entry point so the bundled JAR can open the game with `java -jar`. [Launcher](src/main/java/com/comp2042/Launcher.java)

### Design and source documentation

The single responsibility principle separates movement and collision rules in `Snake` from painting and HUD updates in `GameView`. This allows the grid rules to be tested in JUnit without JavaFX. `Coin` delegates point values and pickup effects to `CoinEffect`, so a temporary speed or wrap effect can be tested independently of the animation loop. `Obstacle` keeps its internal wall coordinates private and returns copies to callers. The submission archive includes the class diagram in `Design.pdf` and the generated reference in `Javadoc/index.html`.

### Test plan and results

Run the JUnit suite from the project folder.

~~~powershell
.\mvnw.cmd -B test
~~~

On a desktop with a display, include the JavaFX integration tests with the following command.

~~~powershell
.\mvnw.cmd -B "-Dsnake.uiTests=true" clean package
~~~

The Windows run passed **44 tests** with zero failures or skips.

| Scenario | Expected result | Test |
| --- | --- | --- |
| Ordinary movement, growth, and invalid turns | Ordinary moves release the tail, pickups grow the body, and an immediate reversal is rejected. | [SnakeMovementTest](src/test/java/com/comp2042/SnakeMovementTest.java) · [GameRulesTest](src/test/java/com/comp2042/GameRulesTest.java) |
| Walls, body collisions, and edge wrapping | A collision leaves the last valid positions intact. Wrapped moves check the landing cell. | [SnakeMovementTest](src/test/java/com/comp2042/SnakeMovementTest.java) |
| Coin effects, wall placement, and unavailable cells | Speed and wrap bonuses expire on the next pickup. Silver walls keep open cells connected. A full or invalid grid returns no available cells. | [CoinEffectTest](src/test/java/com/comp2042/CoinEffectTest.java) · [GridPositionPickerTest](src/test/java/com/comp2042/GridPositionPickerTest.java) |
| Final Classic pickup and Maze survival | Classic wins on the last free cell. Maze keeps moving after the tenth and eleventh pickups and after filling the board. | [ClassicFinalPickupTest](src/test/java/com/comp2042/ClassicFinalPickupTest.java) · [MazeSurvivalUiTest](src/test/java/com/comp2042/MazeSurvivalUiTest.java) |
| Sprint Maze's final move, loss prompts, and reset | The last move can win. An exhausted round shows the loss prompts, and Tab restores the original budget. | [SprintMazeUiTest](src/test/java/com/comp2042/SprintMazeUiTest.java) |
| Menu, preview, guide, and fullscreen | Artwork choices carry into play, the guide opens and scrolls, and F11 toggles fullscreen once per key release. | [AppearanceMenuUiTest](src/test/java/com/comp2042/AppearanceMenuUiTest.java) · [HowToPlayUiTest](src/test/java/com/comp2042/HowToPlayUiTest.java) · [FullscreenShortcutUiTest](src/test/java/com/comp2042/FullscreenShortcutUiTest.java) |

| Manual check on version 1.2 | Observed result |
| --- | --- |
| Select Classic and start playing | Classic opened and play continued to a score of 140. |
| Select Maze and collect 10 coins | Movement stopped after the tenth coin and **YOU WON!** appeared. |
| Press Tab in Maze | The score and coin count reset while the original walls stayed in place. |

## Implemented but not working properly

The v1.5.1 test run passed the gameplay, restart, and interface scenarios in the test plan. The historical playtests below record the earlier rendering and performance issues and the changes made to address them.

During a manual playtest of version 1.3, the player noticed a brief pause just before the snake collected a coin and a low frame rate during play. No frame rate measurement was recorded, and the cause remains unconfirmed.

The version 1.3.2 playtest showed a gap underneath the join between the tail and the adjacent body segment during turns. Version 1.4 draws the tail and body as a continuous shape at that join.

![Close-up from the Maze playtest showing a triangular gap at the tail-to-body join during a turn](docs/playtests/v1.3.2-tail-body-gap-close-up.png)

[Full game frame at 0:00.90](docs/playtests/v1.3.2-tail-body-gap-frame.png)

The earlier Classic manual check covered normal play up to 140 points. The desktop integration test verifies full-board victory on a controlled 2 × 2 board.

## Features not implemented

Players switch between Classic, Maze and Sprint Maze from the start menu. Automatic progression was left out so each mode can be played independently and retains its own rules and restart behavior.

## New Java classes

| Branch | Class | Purpose |
| --- | --- | --- |
| 1.0, carried into 1.1 | [GridPositionPicker.java](src/main/java/com/comp2042/GridPositionPicker.java) | Finds valid, unoccupied board cells for coins and obstacles. |
| 1.0, carried into 1.1 | [GameRulesTest.java](src/test/java/com/comp2042/GameRulesTest.java) and [GridPositionPickerTest.java](src/test/java/com/comp2042/GridPositionPickerTest.java) | Cover controls, power-up selection, scoring, and available cells. |
| 1.2 | [Level.java](src/main/java/com/comp2042/Level.java) | Defines each level's name, objective, starting walls, and move budget. |
| 1.2 | [LevelTest.java](src/test/java/com/comp2042/LevelTest.java) | Covers level goals, reset behavior, and maze connectivity. |
| 1.3 | [Direction.java](src/main/java/com/comp2042/Direction.java) | Defines the four board directions, their coordinate offsets, and which directions are opposite. |
| 1.3 | [SnakeMovementTest.java](src/test/java/com/comp2042/SnakeMovementTest.java) | Exercises movement and collisions using deterministic board positions. |
| 1.4 | [BoardArtwork.java](src/main/java/com/comp2042/BoardArtwork.java) | Draws the grid and wall tiles on the game canvas. |
| 1.4 | [SnakeArtwork.java](src/main/java/com/comp2042/SnakeArtwork.java) | Draws the connected snake outline as it moves, turns, and wraps. |
| 1.4.1 | [SnakeSkin.java](src/main/java/com/comp2042/SnakeSkin.java) | Maps the Jade scale texture along the snake's body, including turns. |
| 1.4.2 | [Appearance.java](src/main/java/com/comp2042/Appearance.java) | Holds a round's selected snake, wall, and floor artwork. |
| 1.4.2 | [FlatSnakeArtwork.java](src/main/java/com/comp2042/FlatSnakeArtwork.java) | Draws the pixel and coral snake styles. |
| 1.4.2 | [CoinSprites.java](src/main/java/com/comp2042/CoinSprites.java) | Loads and shares coin artwork so pickups reuse the image data. |
| 1.4.3 | [CoinEffect.java](src/main/java/com/comp2042/CoinEffect.java) | Applies pickup points, temporary bonuses, and silver wall changes independently of JavaFX. |
| 1.4.3 | [CoinEffectTest.java](src/test/java/com/comp2042/CoinEffectTest.java) and [ObstacleTest.java](src/test/java/com/comp2042/ObstacleTest.java) | Verify pickup behavior and encapsulated obstacle state. |
| 1.5.0 | [JavaFxTestSupport.java](src/test/java/com/comp2042/JavaFxTestSupport.java), [ClassicFinalPickupTest.java](src/test/java/com/comp2042/ClassicFinalPickupTest.java), and [SprintMazeUiTest.java](src/test/java/com/comp2042/SprintMazeUiTest.java) | Run desktop tests for the Classic win and Sprint Maze's move limit. |
| 1.5.1 | [AppearanceMenuUiTest.java](src/test/java/com/comp2042/AppearanceMenuUiTest.java), [FullscreenShortcutUiTest.java](src/test/java/com/comp2042/FullscreenShortcutUiTest.java), [HowToPlayUiTest.java](src/test/java/com/comp2042/HowToPlayUiTest.java), and [MazeSurvivalUiTest.java](src/test/java/com/comp2042/MazeSurvivalUiTest.java) | Verify artwork selection, fullscreen controls, the help dialog, and endless Maze. |
| 1.5.1 | [Launcher.java](src/main/java/com/comp2042/Launcher.java) | Starts JavaFX from the bundled JAR through a plain Java entry point. |

## Modified Java classes

| Class | Changes and rationale |
| --- | --- |
| [Coin.java](src/main/java/com/comp2042/Coin.java) | Chooses from available cells and delegates pickup behavior to its assigned rule. |
| [Obstacle.java](src/main/java/com/comp2042/Obstacle.java) | Keeps obstacle positions in bounds and unique, returns copies of their coordinates, and restores the selected level's starting walls on reset. |
| [Game.java](src/main/java/com/comp2042/Game.java) | Applies Classic's board-filling rule, Maze's endless play, and Sprint Maze's coin target and move limit. Resets score and the selected mode's progress together. |
| [Snake.java](src/main/java/com/comp2042/Snake.java) | Calculates each move, checks the destination, and updates the head and body together. Keeps movement independent of the JavaFX renderer. |
| [GameController.java](src/main/java/com/comp2042/GameController.java) | Validates turns, advances the model, delegates pickup effects, and resets the selected mode on Tab. It also skips spawning when every cell is occupied. |
| [MainMenuController.java](src/main/java/com/comp2042/MainMenuController.java) | Applies the selected level and artwork, initializes the round, and opens the player guide. |
| [GameView.java](src/main/java/com/comp2042/GameView.java) | Draws the board and actors separately, shows the score in each mode and progress in Sprint Maze, and displays shortcuts after a loss. |
| [Main.java](src/main/java/com/comp2042/Main.java) and [ViewManager.java](src/main/java/com/comp2042/ViewManager.java) | Read the build version and show it in the menu and game window so playtests can identify the build. |
| [BlueCoin.java](src/main/java/com/comp2042/BlueCoin.java), [GoldCoin.java](src/main/java/com/comp2042/GoldCoin.java), [RainbowCoin.java](src/main/java/com/comp2042/RainbowCoin.java), and [SilverCoin.java](src/main/java/com/comp2042/SilverCoin.java) | Reuse shared sprites and supply their coin effects through the common `Coin` pickup path. |

## Unexpected problems

- The original Maven Wrapper URL pointed to a missing distribution. Updating it to a specific Maven release made compilation and testing possible.
- The old restart order created a coin before clearing the previous round's obstacles. Version 1.2 restores the selected level's layout before placing the snake and first coin, so Maze begins with the same walls after Tab.
- The old movement code checked obstacles before wrapping. Version 1.3 finds the actual landing cell first, including when the blue coin enables wrapping.
- The bundled JAR failed to launch because its manifest pointed directly to a JavaFX `Application` subclass. Maven now writes `Launcher` as the JAR entry point, which starts JavaFX with the bundled libraries.
