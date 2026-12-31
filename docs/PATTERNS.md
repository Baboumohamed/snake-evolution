# Design Patterns in Snake Evolution

The project uses **exactly four** GoF design patterns—no Singletons, no mutable static state, and no Swing/AWT outside `snake.ui`.

---

## 1. State (`snake.state.game` & `snake.state.stage`)

- **Problem:** Screens (`Menu`, `Playing`, `Paused`, `WorldComplete`, `GameOver`, `Victory`) and evolution forms (`Hatchling`, `Viper`, `Python`, `Dragon`) behave differently. Encoding them with boolean flags and nested `switch` statements would scatter rules across the engine.
- **Why State:** Each state encapsulates its own reactions and transitions cleanly behind a small interface.
- **Rejected alternative:** `enum` + giant `switch` inside `GameEngine`, which violates Open/Closed and makes every new screen or stage touch the whole engine.
- **Classes & roles:**
  - *Context:* `GameEngine` implementing `GameContext`
  - *State (game flow):* `GameState` → `MenuState`, `PlayingState`, `PausedState`, `WorldCompleteState`, `GameOverState`, `VictoryState`
  - *State (evolution):* `SnakeStage` → `HatchlingStage`, `ViperStage`, `PythonStage`, `DragonStage`
- **Real excerpt (`PausedState.java`):**
  ```java
  @Override
  public void handle(GameContext ctx, InputCommand cmd) {
      if (cmd == InputCommand.PAUSE_TOGGLE) {
          ctx.transitionTo(new PlayingState());
      }
  }

  @Override
  public void update(GameContext ctx) {
      // Intentionally empty: pausing freezes all game timers.
  }
  ```
- **Benefit:** Pausing freezes every timer naturally because `PausedState.update(...)` is a no-op. `SnakeStage.next(int growthPoints)` checks thresholds from highest to lowest so one large meal can skip stages.
- **Trade-off:** More small classes (6 game states + 4 stage states) instead of one compact enum.
- **Worked extension (new stage — `PhoenixStage` at 60 GP):**
  1. Create `PhoenixStage implements SnakeStage` (`threshold() = 60`, `pointPercent() = 250`, `canSmash() = true`, `canWrap() = true`).
  2. Add `PHOENIX_THRESHOLD = 60` in `SnakeStage` and check `if (growthPoints >= PHOENIX_THRESHOLD) return new PhoenixStage();` first inside `next(...)`.

---

## 2. Composite (`snake.mission`)

- **Problem:** A single goal (`Eat 8 apples`), a world's checklist (`Garden`), and the full campaign (`Campaign` of 3 worlds) must all be tracked, queried, and rendered uniformly.
- **Why Composite:** Both leaves and groups implement `MissionComponent`, so `GameEngine` and `HudPanel` never check `instanceof`.
- **Rejected alternative:** Separate `List<Mission>` and `List<WorldMissionList>` handling in the engine and UI.
- **Classes & roles:**
  - *Component:* `MissionComponent`
  - *Leaf:* `Mission` (`counter`, `threshold`, `durationSeconds`)
  - *Composite:* `MissionGroup` (never complete while empty)
- **Real excerpt (`MissionGroup.java`):**
  ```java
  @Override
  public boolean isComplete() {
      if (children.isEmpty()) {
          return false;
      }
      for (MissionComponent child : children) {
          if (!child.isComplete()) {
              return false;
          }
      }
      return true;
  }
  ```
- **Benefit:** Adding nested sub-groups or rendering the tree in `HudPanel.drawMissionNode(...)` works recursively with zero `instanceof`. Each leaf pays its `+50` reward exactly once via `drainPendingRewardPoints()`.
- **Trade-off:** Leaves expose `children()` returning an empty list, which adds a small amount of interface surface.
- **Worked extension (new mission — "Eat 2 rotten apples"):**
  In a factory's `createMissions()`, add:
  ```java
  .add(Mission.counter("Eat 2 rotten apples", 2,
          e -> (e instanceof GameEvent.AppleEaten a && a.type() == AppleType.ROTTEN) ? 1 : 0))
  ```

---

## 3. Abstract Factory (`snake.factory`)

- **Problem:** Each world (`Garden`, `Desert`, `Ice`) requires a matching family of objects: layout, tick delay, golden apple lifetime, apples, power-ups, missions, and theme.
- **Why Abstract Factory:** `GameEngine` depends only on `WorldFactory`. Adding a world does not modify the engine.
- **Rejected alternative:** Hard-coding `if (worldIndex == 0) ... else if (worldIndex == 1) ...` inside `GameEngine`.
- **Classes & roles:**
  - *Abstract Factory:* `WorldFactory`
  - *Concrete Factories:* `GardenFactory`, `DesertFactory`, `IceFactory`
  - *Products:* `LevelLayout`, `Apple`, `PowerUp`, `MissionGroup`, `Theme` (plain `int` RGB values so factories stay UI-free)
- **Real excerpt (`WorldFactory.java`):**
  ```java
  public interface WorldFactory {
      String worldName();
      int baseTickMs();
      LevelLayout createLayout();
      Apple createApple(AppleType type, Cell at);
      PowerUp createPowerUp(PowerUpType type, Cell at);
      MissionGroup createMissions();
      Theme createTheme();
  }
  ```
- **Benefit:** The ordered world list is wired in one place (`Main.java`), guaranteeing every world's objects match each other.
- **Trade-off:** Creating a new world means implementing all 7 interface methods.
- **Worked extension (new world — `VolcanoFactory`):**
  1. Create `VolcanoFactory implements WorldFactory` with its own tick delay, layout, missions, and RGB `Theme`.
  2. Add `new VolcanoFactory()` to the list in `Main.java`. No changes to `GameEngine` or `snake.ui`.

---

## 4. Decorator (`snake.decorator`)

- **Problem:** Temporary power-ups (`Speed`, `Slow`, `Shield`, `Ghost`, `Score Doubler`) can be active in any combination. Creating one subclass per combination would cause a combinatorial explosion ($2^5 = 32$ subclasses).
- **Why Decorator:** Each effect wraps `SnakeAbilities` and alters only the methods it cares about.
- **Rejected alternative:** One subclass per effect combination or a monolithic `if/else` block inside `GameEngine`.
- **Classes & roles:**
  - *Component:* `SnakeAbilities`
  - *Concrete Component:* `BaseAbilities`
  - *Base Decorator:* `AbilityDecorator`
  - *Concrete Decorators:* `SpeedDecorator`, `SlowDecorator`, `ShieldDecorator`, `GhostDecorator`, `ScoreDoublerDecorator`
  - *Chain builder:* `ActiveEffects` (rebuilds from `BaseAbilities` in fixed `PowerUpType` enum order so pickup order never matters)
- **Real excerpt (`ActiveEffects.java`):**
  ```java
  public SnakeAbilities buildChain(int baseTickMs, SnakeStage stage) {
      SnakeAbilities chain = new BaseAbilities(baseTickMs, stage);
      for (PowerUpType type : PowerUpType.values()) {
          if (!active.containsKey(type)) {
              continue;
          }
          chain = switch (type) {
              case SPEED -> new SpeedDecorator(chain);
              case SLOW -> new SlowDecorator(chain);
              case SHIELD -> new ShieldDecorator(chain);
              case GHOST -> new GhostDecorator(chain);
              case DOUBLER -> new ScoreDoublerDecorator(chain);
          };
      }
      return chain;
  }
  ```
- **Benefit:** Rebuilding from scratch when an effect starts, expires, or is consumed avoids unlinking wrappers from the middle of a chain. Fixed enum order guarantees `stage % → Speed +5 → Doubler ×2` regardless of pickup order.
- **Trade-off:** A few tiny decorator objects are allocated whenever effects change or expire.
- **Worked extension (new power-up — `MagnetDecorator`):**
  1. Add `MAGNET("Magnet", 5_000L)` to `PowerUpType`.
  2. Add `MagnetDecorator extends AbilityDecorator` overriding the relevant method on `SnakeAbilities`.
  3. Add `case MAGNET -> new MagnetDecorator(chain);` in `ActiveEffects.buildChain(...)`.
