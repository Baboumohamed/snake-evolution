# UML Diagrams — Snake Evolution

All diagrams match the real classes in `src/snake/`.

## 1. State Pattern (Game Flow)

```mermaid
classDiagram
    class GameContext {
        <<interface>>
        +transitionTo(nextState: GameState)
        +startNewCampaign()
        +advanceToNextWorldOrVictory()
        +restartCurrentWorld()
        +queueDirection(direction: Direction)
        +tickSimulation()
        +handleDemoCommand(cmd: InputCommand)
    }
    class GameEngine {
        -state: GameState
        -itemSpawns: ItemSpawnManager
        +handleCommand(cmd: InputCommand)
        +update()
    }
    class GameState {
        <<interface>>
        +onEnter(ctx: GameContext)
        +handle(ctx: GameContext, cmd: InputCommand)
        +update(ctx: GameContext)
        +screen() ScreenId
    }
    GameEngine ..|> GameContext
    GameEngine --> GameState
    MenuState ..|> GameState
    PlayingState ..|> GameState
    PausedState ..|> GameState
    WorldCompleteState ..|> GameState
    GameOverState ..|> GameState
    VictoryState ..|> GameState
```

### Game Flow State Diagram

```mermaid
stateDiagram-v2
    [*] --> Menu
    Menu --> Playing : Enter
    Playing --> Paused : P or Esc
    Paused --> Playing : P or Esc
    Playing --> WorldComplete : All world missions complete
    WorldComplete --> Playing : Enter (next world)
    WorldComplete --> Victory : Enter (after World 3)
    Playing --> GameOver : Fatal collision (no Shield/Grace)
    GameOver --> Playing : R (restart world, restore checkpoint)
    GameOver --> Menu : M
    Victory --> Menu : M
```

## 2. State Pattern (Evolution Stages)

```mermaid
classDiagram
    class SnakeStage {
        <<interface>>
        +name() String
        +pointPercent() int
        +canSmash() boolean
        +canWrap() boolean
        +styleId() String
        +threshold() int
        +nextThreshold() int
        +next(growthPoints: int) SnakeStage
    }
    HatchlingStage ..|> SnakeStage
    ViperStage ..|> SnakeStage
    PythonStage ..|> SnakeStage
    DragonStage ..|> SnakeStage
```

## 3. Composite Pattern (Missions)

```mermaid
classDiagram
    class MissionComponent {
        <<interface>>
        +title() String
        +isComplete() boolean
        +completedCount() int
        +totalCount() int
        +onEvent(event: GameEvent)
        +children() List~MissionComponent~
        +progressText() String
        +drainPendingRewardPoints() int
    }
    class Mission {
        -title: String
        -target: int
        -progress: int
        -complete: boolean
        +counter(...) Mission
        +threshold(...) Mission
        +durationSeconds(...) Mission
    }
    class MissionGroup {
        -title: String
        -children: List~MissionComponent~
        +add(child: MissionComponent) MissionGroup
    }
    Mission ..|> MissionComponent
    MissionGroup ..|> MissionComponent
    MissionGroup o-- MissionComponent
```

## 4. Abstract Factory Pattern (Worlds)

```mermaid
classDiagram
    class WorldFactory {
        <<interface>>
        +worldName() String
        +baseTickMs() int
        +createLayout() LevelLayout
        +createApple(type: AppleType, at: Cell) Apple
        +createPowerUp(type: PowerUpType, at: Cell) PowerUp
        +createMissions() MissionGroup
        +createTheme() Theme
    }
    GardenFactory ..|> WorldFactory
    DesertFactory ..|> WorldFactory
    IceFactory ..|> WorldFactory
    GameEngine --> WorldFactory
```

## 5. Decorator Pattern (Power-Ups)

```mermaid
classDiagram
    class SnakeAbilities {
        <<interface>>
        +tickDelayMs() int
        +pointsForApple(basePoints: int) int
        +canPassObstacles() boolean
        +canPassSelf() boolean
        +hasShield() boolean
    }
    class BaseAbilities {
        -baseTickMs: int
        -stage: SnakeStage
    }
    class AbilityDecorator {
        <<abstract>>
        -wrapped: SnakeAbilities
    }
    class ActiveEffects {
        -active: EnumMap~PowerUpType, Long~
        +activate(type: PowerUpType)
        +advance(deltaMs: long)
        +consumeShield() boolean
        +buildChain(baseTickMs: int, stage: SnakeStage) SnakeAbilities
    }
    BaseAbilities ..|> SnakeAbilities
    AbilityDecorator ..|> SnakeAbilities
    AbilityDecorator o-- SnakeAbilities
    SpeedDecorator --|> AbilityDecorator
    SlowDecorator --|> AbilityDecorator
    ShieldDecorator --|> AbilityDecorator
    GhostDecorator --|> AbilityDecorator
    ScoreDoublerDecorator --|> AbilityDecorator
    ActiveEffects --> SnakeAbilities
```

## 6. Sequence Diagram — One Tick (`GameEngine.tickSimulation()`)

```mermaid
sequenceDiagram
    participant T as Timer/Console
    participant S as PlayingState
    participant E as GameEngine
    participant C as CollisionResolver
    participant I as ItemSpawnManager
    participant M as MissionGroup
    participant A as ActiveEffects
    T->>S: update()
    S->>E: tickSimulation()
    E->>C: resolve(snake, moveDir, layout, ...)
    C-->>E: Result(nextHead, resolution)
    alt Fatal without Shield/Grace
        E->>E: transitionTo(GameOverState)
    else Move allowed or cancelled
        opt Not cancelled
            E->>E: move, smash crate, applyPendingGrowth, consumeItems
        end
        E->>A: advance(dt)
        E->>I: advanceAndExpire(dt, apples, powerUp)
        E->>M: onEvent(events) & drainPendingRewardPoints()
        E->>E: stage = stage.next(growthPoints)
        E->>I: spawnDueItems(...)
        opt currentMissions.isComplete()
            E->>E: transitionTo(WorldCompleteState)
        end
        E->>A: buildChain(baseTickMs, stage)
    end
```
