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
  - *Temporary placeholder:* Minimal `snake.mission.MissionGroup` placeholder so `WorldFactory.createMissions()` compiles; replaced by the full Composite tree in Phase 5.
- [ ] **Phase 5:** Composite missions (`snake.mission`).
- [ ] **Phase 6:** Decorator power-ups (`snake.decorator`).
- [ ] **Phase 7:** Swing interface (`snake.ui`).
- [ ] **Phase 8:** Console mode, logging, high score.
- [ ] **Phase 9:** Full tests and 100-game simulation, balancing.
- [ ] **Phase 10:** Documentation and final cleanup.
