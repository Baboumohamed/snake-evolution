package snake.decorator;

import snake.model.PowerUpType;
import snake.state.stage.SnakeStage;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Tracks active power-up durations and rebuilds the {@link SnakeAbilities}
 * decorator chain from {@link BaseAbilities} in fixed {@link PowerUpType}
 * enum order so results never depend on pickup order.
 */
public final class ActiveEffects {
    private final EnumMap<PowerUpType, Long> active = new EnumMap<>(PowerUpType.class);

    /** Activates or refreshes an effect without stacking. */
    public void activate(PowerUpType type) {
        active.put(type, type.durationMs());
    }

    public boolean isActive(PowerUpType type) {
        return active.containsKey(type);
    }

    public Map<PowerUpType, Long> snapshot() {
        return Collections.unmodifiableMap(new EnumMap<>(active));
    }

    /** Advances timed effects by {@code deltaMs} and removes expired ones. */
    public void advance(long deltaMs) {
        if (deltaMs <= 0) {
            return;
        }
        Iterator<Map.Entry<PowerUpType, Long>> it = active.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<PowerUpType, Long> entry = it.next();
            if (!entry.getKey().isTimed()) {
                continue;
            }
            long next = entry.getValue() - deltaMs;
            if (next <= 0) {
                it.remove();
            } else {
                entry.setValue(next);
            }
        }
    }

    /** Consumes the active Shield, if any. */
    public boolean consumeShield() {
        return active.remove(PowerUpType.SHIELD) != null;
    }

    public void clear() {
        active.clear();
    }

    /** Rebuilds the decorator chain in fixed order: Speed, Slow, Shield, Ghost, Doubler. */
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
}
