# Snake Evolution — Progress

Team: Mohamed Babbou, Oussema Mejri  
Class: ING-INF C  
Academic Year: 2026–2027

## Phases
- [x] **Phase 1:** Project skeleton, `.gitignore`, `PROGRESS.md`, `snake.model` classes.
- [x] **Phase 2:** Movement, collisions, apples, `Spawner`, `ScoreBoard`, tests.
- [x] **Phase 3:** State pattern (`snake.state.game`, `snake.state.stage`).
  - *Temporary placeholder:* `StubContext` inside `test/SnakeTests.java` stands in for `GameEngine`.
  - *Follow-up required:* Pause and state transition tests must be rerun against the real `GameEngine` once it exists.
- [x] **Phase 4:** Abstract Factory (`snake.factory`).
- [x] **Phase 5:** Composite missions (`snake.mission`: `MissionComponent`, `Mission`, `MissionGroup`), wired into all three factories.
- [x] **Phase 6:** Decorator power-ups (`snake.decorator`) + `GameEngine` (exact 14-step tick, real `GameContext`, pause/transition/mission/restart/shield-grace tests verified against real `GameEngine`).
- [x] **Phase 7:** Swing interface (`snake.ui`) and `Main.java` with `--demo` support.
- [x] **Phase 8:** Console mode (`--console`), logging (`logs/game.log`), and high score store (`HighScoreStore`).
- [x] **Phase 9:** Full tests, 100-game seeded simulation, normal-rules campaign-to-Victory test, BOM handling, and log verification.
- [x] **Phase 10:** Documentation (`README.md`, `docs/PATTERNS.md`, `docs/UML.md`, `docs/VIDEO_SCRIPT.md`) and final Section 14 audit.
