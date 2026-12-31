# Snake Evolution

A Java 17 arcade game built with **zero external libraries** (Swing/Java2D + `java.util.logging`) for the **Design Patterns** course (ING-INF, academic year 2026–2027).

## Team
- **Mohamed Babbou**
- **Oussema Mejri**
- **Class:** ING-INF C

---

## Game Rules

- **Board:** 30 × 20 grid (cell size `30 px`). Snake starts each world at `(5,10), (4,10), (3,10)` facing right, waiting for the first direction key.
- **Movement:** No direct reversal; bounded two-turn input queue. Entering the cell vacated by the tail is legal unless growing on that tick. Growth applies 1 segment per tick.
- **Apples:**
  - **Red:** `+10` pts, grow 1, `+1` growth point (1 always on board).
  - **Golden:** `+30` pts, grow 1, `+3` growth points (every `10 s`, world-specific lifetime).
  - **Rotten:** `−10` pts, shrink 2, `0` growth points (every `15 s`, lives `8 s`). Score never drops below `0`; length never drops below `3`.
- **Evolution Stages:**
  | Stage | Growth Points | Point Multiplier | Ability |
  |---|---:|---:|---|
  | Hatchling | 0 | ×1.0 | None |
  | Viper | 6 | ×1.5 | Better score |
  | Python | 18 | ×1.5 | Can smash crates (length ≥ 5, costs 2 tail segments) |
  | Dragon | 35 | ×2.0 | Smash crates + wrap through board borders |
- **Power-ups** (1 on board at a time, spawns every `12 s`, stays `8 s`; re-pickup refreshes duration):
  - **Speed Boost** (`6 s`): tick delay × 0.7, `+5` bonus on positive apples
  - **Slow Time** (`6 s`): tick delay × 1.4
  - **Shield** (until used): absorbs 1 fatal collision + `1 s` grace period (cancelled turn discarded, facing unchanged)
  - **Ghost** (`5 s`): passes through own body, rocks, and crates (not the border)
  - **Score Doubler** (`8 s`): positive apple points × 2
- **Worlds & Missions** (`+50` unmultiplied reward per completed mission; restarting a world restores the world-start checkpoint):
  - **World 1 — Garden** (`160 ms`, golden `8 s`): 4 crates. Missions: eat 8 apples, reach length 10.
  - **World 2 — Desert** (`140 ms`, golden `6 s`): rock walls + 4 crates. Missions: eat 12 apples, eat 3 golden apples, survive 60 s.
  - **World 3 — Ice** (`120 ms`, golden `5 s`): four 2×2 pillars, split wall + 4 crates. Missions: eat 15 apples, collect 3 power-ups, smash 2 crates, reach Dragon stage.

---

## Controls

### Swing Mode
- **Move:** Arrow keys, `WASD`, or `ZQSD` (AZERTY)
- **Start / Next world:** `Enter`
- **Pause / Resume:** `P` or `Esc`
- **Retry world (Game Over):** `R`
- **Menu (Game Over / Victory):** `M`
- **Demo shortcuts (`--demo` only):** `1`–`3` jump to worlds 1–3; `F1`–`F4` jump to Hatchling/Viper/Python/Dragon (sets growth points to `0/6/18/35`; best score is **never** saved in demo mode).

### Console Mode (`--console`)
- One input line = one tick: `w`, `a`, `s`, `d` (move + tick), empty line (continue straight / start from menu), `p` (pause/resume), `c` or `enter` (confirm), `r` (retry world), `m` (menu), `q` (quit).
- Leading UTF-8 BOM is stripped automatically. With `--demo`, `1`–`3` and `f1`–`f4` also work.

---

## The Four Design Patterns

| Pattern | Package | Role |
|---|---|---|
| **State** | `snake.state.game`, `snake.state.stage` | Game flow screens (6 states) & evolution forms (4 stages) |
| **Composite** | `snake.mission` | Uniform tree of `Mission` leaves and `MissionGroup` composites (no `instanceof`) |
| **Abstract Factory** | `snake.factory` | Consistent world families (`GardenFactory`, `DesertFactory`, `IceFactory`) |
| **Decorator** | `snake.decorator` | Composable temporary power-ups rebuilt in fixed enum order |

See [docs/PATTERNS.md](docs/PATTERNS.md), [docs/UML.md](docs/UML.md), and [docs/VIDEO_SCRIPT.md](docs/VIDEO_SCRIPT.md) for full details.

---

## Project Structure

```text
src/snake/
  Main.java
  model/        Cell, Direction, Snake, Apple, AppleType, PowerUp, PowerUpType,
                Obstacle, ObstacleType, LevelLayout, Theme, GameEvent, InputCommand
  state/game/   GameState, GameContext, ScreenId, MenuState, PlayingState,
                PausedState, WorldCompleteState, GameOverState, VictoryState
  state/stage/  SnakeStage, HatchlingStage, ViperStage, PythonStage, DragonStage
  mission/      MissionComponent, Mission, MissionGroup
  factory/      WorldFactory, GardenFactory, DesertFactory, IceFactory
  decorator/    SnakeAbilities, BaseAbilities, AbilityDecorator, SpeedDecorator,
                SlowDecorator, ShieldDecorator, GhostDecorator, ScoreDoublerDecorator,
                ActiveEffects
  engine/       GameEngine, ItemSpawnManager, CollisionResolver, Spawner,
                ScoreBoard, HighScoreStore
  logging/      GameLog
  ui/           GameFrame, BoardPanel, HudPanel, SnakeRenderer, KeyMapper
  console/      ConsoleGame
test/           SnakeTests.java
docs/           PATTERNS.md, UML.md, VIDEO_SCRIPT.md
```

---

## Compile & Run

### Windows Command Prompt (CMD)
```cmd
dir /s /b src\*.java test\*.java > sources.txt
javac -Xlint:all -d bin @sources.txt
del sources.txt

:: Run tests & 100-game simulation
java -cp bin SnakeTests

:: Run Swing UI
java -cp bin snake.Main

:: Run Swing UI with demo shortcuts (does not save best score)
java -cp bin snake.Main --demo

:: Run console mode
java -cp bin snake.Main --console
```

### Bash (Linux / macOS / Git Bash)
```bash
find src test -name "*.java" > sources.txt
javac -Xlint:all -d bin @sources.txt
rm sources.txt

# Run tests & 100-game simulation
java -cp bin SnakeTests

# Run Swing UI
java -cp bin snake.Main

# Run Swing UI with demo shortcuts (does not save best score)
java -cp bin snake.Main --demo

# Run console mode
java -cp bin snake.Main --console
```

---

## Testing Notes
`test/SnakeTests.java` runs **42 tests** with zero external dependencies (exit code `0` on pass, `1` on failure), covering movement rules, collisions, state transitions, evolution thresholds/skips, factories, missions, decorators, shield grace period, `HighScoreStore` (with temp files), `GameLog` event verification, a scripted full-campaign Victory test, and a 100-game seeded simulation (≤ 5,000 ticks/game).

- **Full Victory test (`fullNormalRulesCampaignReachesVictory`):** Runs with `demoMode = false` and completes all 9 missions to reach `VICTORY`, but places apples/power-ups on the board through test helper methods to avoid waiting on RNG.
- **100-game simulation (`hundredSeededGamesSimulation`):** Uses a greedy Manhattan autopilot that passed every invariant with zero exceptions (`Garden=100, Desert=99, Ice=13`; `Hatchling=100, Viper=100, Python=43, Dragon=15`; `GameOver=20, TickLimit=80, Victory=0`). Because the simple autopilot does not seek golden apples or crates, it did not reach `Victory`.
