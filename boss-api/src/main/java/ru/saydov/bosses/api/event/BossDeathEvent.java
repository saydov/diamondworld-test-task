package ru.saydov.bosses.api.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import ru.saydov.bosses.api.boss.Boss;
import ru.saydov.bosses.api.boss.value.PlayerDamage;

import java.util.List;

/**
 * Событие смерти босса со снимком топ-3 игроков по урону.
 * Не отменяемо — смерть уже произошла, событие служит для побочных эффектов (БД, чат).
 */
@Getter
@ToString
@RequiredArgsConstructor
public class BossDeathEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    @NotNull
    private final Boss boss;

    @NotNull
    private final List<PlayerDamage> topDamagers;

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static @NotNull HandlerList getHandlerList() {
        return HANDLERS;
    }
}
