# Snake Evolution

![Java 17+](https://img.shields.io/badge/Java-17%2B-ED8B00?logo=openjdk&logoColor=white)
![Dependencies](https://img.shields.io/badge/dependencies-none-brightgreen)
![Design Patterns](https://img.shields.io/badge/design%20patterns-4%20GoF-blue)
![UI](https://img.shields.io/badge/UI-Swing%20%26%20Console-555555)
![Tests](https://img.shields.io/badge/tests-42%20passing-brightgreen)

A Java 17 arcade game built with zero external libraries (Swing/Java2D and `java.util.logging`) showcasing four GoF design patterns for the Design Patterns course (ING-INF, 2026–2027).

## Screenshots

![Snake Evolution main menu](docs/images/menu.png)

| Garden (World 1) | Desert (World 2) |
|---|---|
| ![Garden world](docs/images/garden.png) | ![Desert world](docs/images/desert.png) |
| **Ice (World 3)** | **Dragon Stage** |
| ![Ice world](docs/images/ice.png) | ![Dragon stage](docs/images/dragon.png) |

## Features

- **Two frontends, one engine:** Java2D Swing window (`900 × 600` board + HUD) and turn-by-turn console mode (`--console`) sharing `GameEngine` with zero Swing/AWT imports outside `snake.ui`.
- **Three worlds & missions:** Garden, Desert, and Ice with distinct layouts, tick speeds, golden apple lifetimes, color palettes, and mission checklists (`+50` reward per mission).
- **Evolution & abilities:** Grow from Hatchling to Dragon with crate smashing and border wrapping, plus five composable power-ups with game-time timers.
- **Demo mode (`--demo`):** Instant world/stage jumps for demonstrations; never overwrites `highscore.txt`.
- **Logging & persistence:** Significant events logged to `logs/game.log` via `java.util.logging` (no per-tick spam); best score safely persisted to `highscore.txt`.
- **Pure Java 17:** Zero external dependencies, no Singleton, no mutable static state, single injected `Random`.

## Quick Start

**Requirements:** Java 17 or newer (`javac` and `java`). No build tool or external libraries needed.

### Windows Command Prompt (CMD)
```cmd
dir /s /b src\*.java test\*.java > sources.txt
javac -Xlint:all -d bin @sources.txt
del sources.txt

:: Run tests and 100-game simulation
java -cp bin SnakeTests

:: Run Swing UI
java -cp bin snake.Main

:: Run Swing UI with demo shortcuts
java -cp bin snake.Main --demo

:: Run console mode
java -cp bin snake.Main --console
```

### Bash (Linux / macOS / Git Bash)
```bash
find src test -name "*.java" > sources.txt
javac -Xlint:all -d bin @sources.txt
rm sources.txt

# Run tests and 100-game simulation
java -cp bin SnakeTests

# Run Swing UI
java -cp bin snake.Main

# Run Swing UI with demo shortcuts
java -cp bin snake.Main --demo

# Run console mode
java -cp bin snake.Main --console
```

*(Fresh-clone compile and test verified on Windows CMD; bash commands were not run because `/bin/bash` is unavailable on this machine.)*

## Controls

| Mode | Action | Keys / Commands |
|---|---|---|
| **Swing** | Move | Arrow keys, `WASD`, or `ZQSD` (AZERTY) |
| **Swing** | Start / Next world | `Enter` |
| **Swing** | Pause / Resume | `P` or `Esc` |
| **Swing** | Retry world (Game Over) | `R` |
| **Swing** | Return to menu (Game Over / Victory) | `M` |
| **Console (`--console`)** | Move + advance 1 tick | `w`, `a`, `s`, `d` |
| **Console (`--console`)** | Continue straight / Start from menu | Empty line (`Enter`) |
| **Console (`--console`)** | Pause / Confirm / Retry / Menu / Quit | `p` / `c` or `enter` / `r` / `m` / `q` |
| **Demo (`--demo`)** | Jump to world 1–3 | `1`, `2`, `3` |
| **Demo (`--demo`)** | Jump to stage (sets GP to `0/6/18/35`) | `F1`–`F4` (`f1`–`f4` in console) |

## Gameplay

### Apples
| Apple | Base Points | Effect | Growth Points | Spawn Rule |
|---|---:|---|---:|---|
| Red | `+10` | Grow 1 | `+1` | 1 always on board |
| Golden | `+30` | Grow 1 | `+3` | Every `10 s`, world-specific lifetime |
| Rotten | `−10` | Shrink 2 | `0` | Every `15 s`, lives `8 s` |

Length never drops below `3`; score never drops below `0`.

### Evolution Stages
| Stage | From GP | Multiplier | New Ability |
|---|---:|---:|---|
| Hatchling | 0 | ×1.0 | — |
| Viper | 6 | ×1.5 | Better score |
| Python | 18 | ×1.5 | Smash crates (length ≥ 5, costs 2 tail segments) |
| Dragon | 35 | ×2.0 | Smash crates + wrap through board borders |

### Power-ups
| Power-up | Duration | Effect |
|---|---|---|
| Speed Boost | `6 s` | Tick delay × 0.7, `+5` bonus on positive apples |
| Slow Time | `6 s` | Tick delay × 1.4 |
| Shield | Until used | Absorbs 1 fatal collision + `1 s` grace period |
| Ghost | `5 s` | Pass through own body, rocks, and crates (not borders) |
| Score Doubler | `8 s` | Positive apple points × 2 |

One power-up may be on the board at a time (spawns every `12 s`, stays `8 s`). Re-picking refreshes duration without stacking.

### Worlds
| World | Tick | Golden Lifetime | Obstacles | Missions (`+50` each) |
|---|---:|---:|---|---|
| Garden | `160 ms` | `8 s` | 4 crates | Eat 8 apples, reach length 10 |
| Desert | `140 ms` | `6 s` | 2 rock walls, 4 crates | Eat 12 apples, eat 3 golden apples, survive 60 s |
| Ice | `120 ms` | `5 s` | 4 pillars (2×2), split wall, 4 crates | Eat 15 apples, collect 3 power-ups, smash 2 crates, reach Dragon |

## Design Patterns

| Pattern | Problem Solved | Package | Key Classes |
|---|---|---|---|
| **State** | Encapsulate screen flow and snake evolution rules without scattered flag switches | `snake.state.game`, `snake.state.stage` | `GameState`, `MenuState`, `PlayingState`, `PausedState`, `SnakeStage`, `HatchlingStage`, `DragonStage` |
| **Composite** | Track and render single missions, world checklists, and the campaign uniformly without `instanceof` | `snake.mission` | `MissionComponent`, `Mission`, `MissionGroup` |
| **Abstract Factory** | Build matching world layouts, items, missions, and RGB themes without changing the engine | `snake.factory` | `WorldFactory`, `GardenFactory`, `DesertFactory`, `IceFactory` |
| **Decorator** | Combine 5 temporary power-ups cleanly without subclass explosion or pickup-order bugs | `snake.decorator` | `SnakeAbilities`, `BaseAbilities`, `AbilityDecorator`, `ActiveEffects`, 5 concrete decorators |

Detailed explanations, trade-offs, and worked extensions: [docs/PATTERNS.md](docs/PATTERNS.md) · Diagrams: [docs/UML.md](docs/UML.md) · Presentation outline: [docs/VIDEO_SCRIPT.md](docs/VIDEO_SCRIPT.md).

## Architecture Overview

```mermaid
flowchart LR
    UI["snake.ui (Swing)"] --> Engine["snake.engine (GameEngine)"]
    CLI["snake.console (ConsoleGame)"] --> Engine
    Main["snake.Main"] --> Engine
    Engine --> GameState["snake.state.game"]
    Engine --> Stage["snake.state.stage"]
    Engine --> Factory["snake.factory"]
    Engine --> Mission["snake.mission"]
    Engine --> Decorator["snake.decorator"]
    Engine --> Spawn["ItemSpawnManager / Spawner"]
    Engine --> Log["snake.logging / HighScoreStore"]
```

## Project Structure

```text
src/snake/
  Main.java
  model/        Cell, Direction, Snake, Apple, AppleType, PowerUp, PowerUpType,
                Obstacle, ObstacleType, LevelLayout, Theme, GameEvent, InputCommand
  state/game/   GameState, GameContext, ScreenId, 6 concrete states
  state/stage/  SnakeStage, HatchlingStage, ViperStage, PythonStage, DragonStage
  mission/      MissionComponent, Mission, MissionGroup
  factory/      WorldFactory, GardenFactory, DesertFactory, IceFactory
  decorator/    SnakeAbilities, BaseAbilities, AbilityDecorator, ActiveEffects, 5 decorators
  engine/       GameEngine, ItemSpawnManager, CollisionResolver, Spawner,
                ScoreBoard, HighScoreStore
  logging/      GameLog
  ui/           GameFrame, BoardPanel, HudPanel, SnakeRenderer, KeyMapper
  console/      ConsoleGame
test/           SnakeTests.java
docs/           PATTERNS.md, UML.md, VIDEO_SCRIPT.md
```

## Testing

`test/SnakeTests.java` runs **42 dependency-free tests** (exits `0` on pass, `1` on failure) covering movement/queue rules, collisions, crate smashing, border wrap, evolution thresholds and skips, factories, missions, decorators, shield grace period, real `GameEngine` pause/transitions/restart, `HighScoreStore` temp-file cases, `GameLog` event verification, a scripted full-campaign Victory test, and a 100-game seeded simulation (≤ 5,000 ticks/game).

- **Full Victory test (`fullNormalRulesCampaignReachesVictory`):** Runs with `demoMode = false` and completes all 9 missions to reach `VICTORY`, **placing apples and power-ups by hand through test helpers** rather than waiting for random spawns.
- **100-game simulation (`hundredSeededGamesSimulation`):** Runs a simple greedy Manhattan autopilot checking length ≥ 3, score ≥ 0, free-cell item placement, and zero exceptions after every tick (`Garden=100, Desert=99, Ice=13`; `Hatchling=100, Viper=100, Python=43, Dragon=15`; `GameOver=20, TickLimit=80, Victory=0`). Because the autopilot does not target golden apples or crates, it never reached `Victory`.

## Team

- **Mohamed Babbou**
- **Oussema Mejri**
- **Class:** ING-INF C — Academic year 2026–2027
