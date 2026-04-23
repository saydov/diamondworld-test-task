package ru.saydov.bosses.api.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import ru.saydov.bosses.api.boss.Boss;

/**
 * Событие появления босса в мире — публикуется после применения экипировки, атрибутов
 * и регистрации в индексе. Не отменяемо.
 */
@Getter
@ToString
@RequiredArgsConstructor
public class BossSpawnEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    @NotNull
    private final Boss boss;

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static @NotNull HandlerList getHandlerList() {
        return HANDLERS;
    }
}
