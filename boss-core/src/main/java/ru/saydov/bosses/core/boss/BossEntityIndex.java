package ru.saydov.bosses.core.boss;

import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.saydov.bosses.api.boss.Boss;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Индекс «UUID сущности → живой босс» для O(1) поиска в обработчиках событий.
 * Не потокобезопасен — рассчитан на главный поток сервера.
 */
public final class BossEntityIndex {

    private final Map<UUID, Boss> entityToBoss = new HashMap<>();

    public void register(@NotNull UUID entityId, @NotNull Boss boss) {
        entityToBoss.put(entityId, boss);
    }

    public void unregister(@NotNull UUID entityId) {
        entityToBoss.remove(entityId);
    }

    public @Nullable Boss findByEntity(@NotNull Entity entity) {
        return entityToBoss.get(entity.getUniqueId());
    }
}
