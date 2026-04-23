package ru.saydov.bosses.api.config;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.boss.BossId;
import ru.saydov.bosses.api.boss.value.BossLocation;

import java.time.Duration;

/**
 * Настройки одного босса из {@code config.yml} — поля п. 1.2.1 и 1.3.1 ТЗ:
 * локация, время респавна, отображаемое имя, max HP, базовый урон.
 */
@Getter
@ToString
@Builder
@Accessors(fluent = true)
public final class BossConfig {

    @NotNull
    private final BossId id;

    /** MiniMessage-строка; применяется как customName при спавне. */
    @NotNull
    private final String displayName;

    @NotNull
    private final BossLocation spawnLocation;

    @NotNull
    private final Duration respawnTime;

    private final double maxHealth;

    private final double baseDamage;
}
