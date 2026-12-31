# Video Script Outline — Snake Evolution (~5 min 30 s)

**Team (ING-INF C):** Mohamed Babbou & Oussema Mejri  
**Speaking split:** Each member presents **two** design patterns evenly.  
**Note:** This is an outline with cues (not text to read word for word). Record in your own voices (no AI narration), upload to Google Drive with *"Anyone with the link — Viewer"*.

---

### 1. Introduction & Team — `0:30` (Both)
- **Show:** `README.md` or title screen (`java -cp bin snake.Main`)
- Introduce Mohamed Babbou & Oussema Mejri (ING-INF C, 2026–2027).
- Briefly state goal: Snake Evolution in Java 17, zero external libraries, 4 GoF patterns.

### 2. Gameplay Demo — `1:15` (Both)
- **Show:** Running game with `java -cp bin snake.Main --demo`
- **Mohamed (`0:40`):** Start Garden world, eat red/golden apple, pause with `P`/`Esc` (clock freezes), explain power-up pickup & Shield grace period.
- **Oussema (`0:35`):** Use `--demo` keys (`2`, `3`, `F3`, `F4`) to preview Desert & Ice worlds, Python crate smashing, Dragon border wrap, and mention console mode (`java -cp bin snake.Main --console`).

### 3. Design Problems — `0:30` (Mohamed)
- **Show:** `src/snake/` package tree & `src/snake/engine/GameEngine.java`
- Outline the 4 problems without patterns: tangled state `switch` flags, duplicated mission tracking, hard-coded world setup, and subclass explosion for power-up combos.
- Briefly point out `ItemSpawnManager.java` keeping `GameEngine` under 250 lines and strict UI separation (no Swing/AWT outside `snake.ui`).

### 4. Pattern 1: State — `0:45` (Mohamed)
- **Show:** `src/snake/state/game/GameState.java`, `PausedState.java`, `src/snake/state/stage/SnakeStage.java`
- Explain both uses: game-flow screens and evolution stages.
- Highlight why `PausedState.update()` being empty freezes all game-time timers automatically, and how `next(growthPoints)` handles skipping stages.

### 5. Pattern 2: Composite — `0:40` (Oussema)
- **Show:** `src/snake/mission/MissionComponent.java`, `Mission.java`, `MissionGroup.java`, `HudPanel.java`
- Show how `Mission` leaves and `MissionGroup` composites share one interface.
- Point out recursive HUD rendering via `children()` with **zero `instanceof`**, and `+50` reward paid once per leaf.

### 6. Pattern 3: Abstract Factory — `0:40` (Oussema)
- **Show:** `src/snake/factory/WorldFactory.java`, `GardenFactory.java`, `DesertFactory.java`, `IceFactory.java`, `Main.java`
- Explain how each factory produces a matching world family (layout, tick, golden lifetime, apples, power-ups, missions, RGB `Theme`).
- Show how `GameEngine` never names a concrete world; adding a world only requires one new factory wired in `Main.java`.

### 7. Pattern 4: Decorator — `0:40` (Mohamed)
- **Show:** `src/snake/decorator/SnakeAbilities.java`, `AbilityDecorator.java`, `SpeedDecorator.java`, `ActiveEffects.java`
- Explain combining 5 power-ups without $2^5$ subclasses.
- Show `ActiveEffects.buildChain(...)` rebuilding from `BaseAbilities` in fixed enum order so pickup order never affects points (`stage % → Speed +5 → Doubler ×2`).

### 8. Tests & Conclusion — `0:30` (Oussema)
- **Show:** Terminal output of `java -cp bin SnakeTests` and `logs/game.log`
- Mention 42 dependency-free tests passing, 100-game seeded simulation passing all invariants (note honestly: greedy autopilot did not reach Victory; full Victory test places items via test helpers).
- Recap how the 4 patterns improve extensibility, maintainability, and separation of concerns.
