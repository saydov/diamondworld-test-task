package ru.saydov.bosses.api.boss;

import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.saydov.bosses.api.boss.value.BossLocation;
import ru.saydov.bosses.api.combat.CombatTracker;

import java.time.Duration;

/**
 * Read-only представление живого экземпляра босса.
 *
 * <p>Жизненный цикл: {@link BossStatus#WAITING} → {@link BossStatus#ALIVE} → {@link BossStatus#WAITING}.
 * Мутаторы вынесены в internal-SPI {@link ManagedBoss} — инфраструктурный код работает с ним,
 * потребители публичного API получают только этот интерфейс.
 *
 * <p>Все методы вызываются из главного потока сервера Bukkit.
 */
public interface Boss {

    @NotNull BossId id();

    @NotNull BossDefinition definition();

    @NotNull BossStatus status();

    /** Точка появления из актуального конфига; {@link BossLocation#toBukkit()} может вернуть {@code null}. */
    @NotNull BossLocation spawnLocation();

    /** {@code null} в состоянии {@link BossStatus#WAITING}; живая сущность в {@link BossStatus#ALIVE}. */
    @Nullable LivingEntity entity();

    @NotNull CombatTracker combatTracker();

    /** {@link Duration#ZERO} если босс жив или время уже пришло. */
    @NotNull Duration timeUntilSpawn();
}
