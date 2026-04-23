package ru.saydov.bosses.api.model;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.boss.BossId;
import ru.saydov.bosses.api.boss.value.PlayerDamage;

import java.time.Instant;
import java.util.List;

/**
 * DTO записи об одном убийстве босса — сохраняется в {@code boss_kills} и публикуется
 * в {@link ru.saydov.bosses.api.event.BossDeathEvent}.
 */
@Getter
@ToString
@Builder
@Accessors(fluent = true)
public final class BossKill {

    @NotNull
    private final BossId bossId;

    @NotNull
    private final Instant killedAt;

    /** Отсортирован по убыванию урона; может быть короче 3 или пустым. */
    @NotNull
    private final List<PlayerDamage> topDamagers;
}
