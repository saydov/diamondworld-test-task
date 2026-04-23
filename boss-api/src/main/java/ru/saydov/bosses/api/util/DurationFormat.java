package ru.saydov.bosses.api.util;

import lombok.experimental.UtilityClass;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import ru.saydov.bosses.api.locale.Localization;
import ru.saydov.bosses.api.locale.MessageKey;

import java.time.Duration;
import java.util.ArrayList;

/**
 * Человекочитаемый формат длительности («5 мин 30 сек»). Единицы и разделитель —
 * из ключей {@code time.*} локализации.
 */
@UtilityClass
public class DurationFormat {

    private static final long SECONDS_PER_HOUR = 3_600L;
    private static final long SECONDS_PER_MINUTE = 60L;
    private static final MessageKey HOURS_KEY = MessageKey.of("time.hours");
    private static final MessageKey MINUTES_KEY = MessageKey.of("time.minutes");
    private static final MessageKey SECONDS_KEY = MessageKey.of("time.seconds");
    private static final MessageKey ZERO_KEY = MessageKey.of("time.zero");
    private static final MessageKey SEPARATOR_KEY = MessageKey.of("time.separator");

    /** Отрицательные и меньше секунды длительности возвращают {@code time.zero}. */
    public @NotNull Component humanReadable(@NotNull Duration duration, @NotNull Localization localization) {
        if (duration.isNegative() || duration.toMillis() < 1000L) {
            return localization.message(ZERO_KEY);
        }

        var totalSeconds = duration.toSeconds();
        var hours = totalSeconds / SECONDS_PER_HOUR;
        var minutes = totalSeconds % SECONDS_PER_HOUR / SECONDS_PER_MINUTE;
        var seconds = totalSeconds % SECONDS_PER_MINUTE;

        var parts = new ArrayList<Component>(3);
        if (hours > 0) {
            parts.add(localization.message(HOURS_KEY, hours));
        }
        if (minutes > 0) {
            parts.add(localization.message(MINUTES_KEY, minutes));
        }
        if (seconds > 0) {
            parts.add(localization.message(SECONDS_KEY, seconds));
        }

        return joinParts(parts, localization);
    }

    private Component joinParts(ArrayList<Component> parts, Localization localization) {
        if (parts.isEmpty()) {
            return localization.message(ZERO_KEY);
        }

        var separator = localization.message(SEPARATOR_KEY);
        var result = parts.get(0);
        for (var i = 1; i < parts.size(); i++) {
            result = result.append(separator).append(parts.get(i));
        }
        return result;
    }
}
