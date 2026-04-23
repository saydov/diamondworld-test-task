package ru.saydov.bosses.core.util;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.saydov.bosses.api.util.PlayerLocator;

/**
 * Реализация {@link PlayerLocator} поверх {@code world.getPlayers()}.
 * Один проход — O(N), где N — число игроков в мире источника.
 */
public final class BukkitPlayerLocator implements PlayerLocator {

    @Override
    public @Nullable Player nearest(@NotNull LivingEntity source, double rangeBlocks) {
        var origin = source.getLocation();
        var rangeSquared = rangeBlocks * rangeBlocks;

        Player nearest = null;
        var nearestDistanceSquared = Double.POSITIVE_INFINITY;
        for (var player : source.getWorld().getPlayers()) {
            var distanceSquared = player.getLocation().distanceSquared(origin);
            if (distanceSquared <= rangeSquared && distanceSquared < nearestDistanceSquared) {
                nearest = player;
                nearestDistanceSquared = distanceSquared;
            }
        }
        return nearest;
    }
}
