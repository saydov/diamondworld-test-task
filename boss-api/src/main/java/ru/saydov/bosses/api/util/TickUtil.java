package ru.saydov.bosses.api.util;

import lombok.experimental.UtilityClass;

import java.time.Duration;

/**
 * Преобразование {@link Duration} ↔ тики Minecraft (20 tps).
 */
@UtilityClass
public class TickUtil {

    public static final long TICKS_PER_SECOND = 20L;

    private static final long MILLIS_PER_TICK = 1000L / TICKS_PER_SECOND;

    /** Возвращает 0 для отрицательных и меньше одного тика (50 мс). */
    public long toTicks(Duration duration) {
        var millis = duration.toMillis();
        if (millis <= 0L) {
            return 0L;
        }
        return millis / MILLIS_PER_TICK;
    }
}
