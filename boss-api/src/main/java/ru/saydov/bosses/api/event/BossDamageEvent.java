package ru.saydov.bosses.api.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import ru.saydov.bosses.api.boss.Boss;
import ru.saydov.bosses.api.damage.DamageType;

/**
 * Событие получения боссом урона после применения защиты и записи в трекер боя.
 * Атакующий может быть {@code null} (окружение или сущность без источника-игрока).
 */
@Getter
@ToString
@RequiredArgsConstructor
public class BossDamageEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    @NotNull
    private final Boss boss;

    @Nullable
    private final Player attacker;

    @NotNull
    private final DamageType damageType;

    private final double finalDamage;

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static @NotNull HandlerList getHandlerList() {
        return HANDLERS;
    }
}
