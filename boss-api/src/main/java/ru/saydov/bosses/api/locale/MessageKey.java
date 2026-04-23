package ru.saydov.bosses.api.locale;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * YAML-путь к строке локализации (например, {@code boss.death.broadcast.header}).
 * Регистр сохраняется — YAML-ключи регистрозависимы.
 */
public record MessageKey(String path) {

    @Contract("_ -> new")
    public static @NotNull MessageKey of(@NotNull String path) {
        if (path.isBlank()) {
            throw new IllegalArgumentException("Invalid message key path: " + path);
        }
        return new MessageKey(path);
    }
}
