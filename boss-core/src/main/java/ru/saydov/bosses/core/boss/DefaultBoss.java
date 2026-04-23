package ru.saydov.bosses.core.boss;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.saydov.bosses.api.boss.BossDefinition;
import ru.saydov.bosses.api.boss.BossId;
import ru.saydov.bosses.api.boss.BossStatus;
import ru.saydov.bosses.api.boss.ManagedBoss;
import ru.saydov.bosses.api.boss.value.BossLocation;
import ru.saydov.bosses.api.combat.CombatTracker;
import ru.saydov.bosses.api.config.BossConfig;
import ru.saydov.bosses.api.config.BossesConfig;

import java.time.Duration;
import java.time.Instant;

/**
 * Мутабельная реализация {@link ManagedBoss}. Делегирует «конфигурационные» значения
 * ({@link #spawnLocation()}, респавн) к актуальному {@link BossesConfig}, чтобы
 * {@code /bosses reload} применялся без пересоздания объекта.
 *
 * <p>Переходы жизненного цикла выполняются только через {@link #spawn} / {@link #markDead},
 * открытых setter'ов на {@code status}/{@code entity}/{@code lastDeathAt} нет:
 * это сохраняет инварианты (например, {@code status == ALIVE} ⇔ {@code entity != null}).
 */
@Getter
@ToString
@Builder
@Accessors(fluent = true, chain = false)
public final class DefaultBoss implements ManagedBoss {

    @NotNull
    private final BossId id;

    @NotNull
    private final BossDefinition definition;

    @NotNull
    private final BossesConfig config;

    @NotNull
    private BossStatus status;

    @Nullable
    private LivingEntity entity;

    @NotNull
    private CombatTracker combatTracker;

    @Nullable
    private Instant lastDeathAt;

    @Override
    public @NotNull BossLocation spawnLocation() {
        return bossConfigOrThrow().spawnLocation();
    }

    @Override
    public @NotNull Duration timeUntilSpawn() {
        if (status == BossStatus.ALIVE || lastDeathAt == null) {
            return Duration.ZERO;
        }
        var elapsed = Duration.between(lastDeathAt, Instant.now());
        var remaining = bossConfigOrThrow().respawnTime().minus(elapsed);
        return remaining.isNegative() ? Duration.ZERO : remaining;
    }

    @Override
    public void spawn(@NotNull LivingEntity entity) {
        this.entity = entity;
        this.status = BossStatus.ALIVE;
    }

    @Override
    public void markDead(@NotNull CombatTracker freshTracker) {
        this.entity = null;
        this.status = BossStatus.WAITING;
        this.combatTracker = freshTracker;
        this.lastDeathAt = Instant.now();
    }

    private BossConfig bossConfigOrThrow() {
        return config.boss(id).orElseThrow(() -> new IllegalStateException("Missing config for boss: " + id.value()));
    }
}
