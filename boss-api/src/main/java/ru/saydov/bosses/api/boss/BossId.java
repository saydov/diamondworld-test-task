package ru.saydov.bosses.api.boss;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * Идентификатор типа босса — ключ реестра, БД и конфига.
 *
 * <p>Нормализация (lowercase + trim) выполняется в каноническом конструкторе,
 * так что {@code new BossId("ROBBER")} и {@code BossId.of("ROBBER")} дают одно
 * и то же значение.
 */
public record BossId(String value) {

    public BossId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Invalid boss id: " + value);
        }
        value = value.trim().toLowerCase();
    }

    @Contract("_ -> new")
    public static @NotNull BossId of(@NotNull String value) {
        return new BossId(value);
    }
}
