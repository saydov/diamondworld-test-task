package ru.saydov.bosses.api.boss.value;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Координаты точки появления босса в виде YAML-дружественного снимка.
 *
 * <p>Хранит имя мира, а не ссылку на {@link World} — мир может быть не загружен
 * в момент создания. Конвертируется в {@link Location} через {@link #toBukkit()}
 * с lookup в момент вызова.
 */
public record BossLocation(@Nullable String worldName, double x, double y, double z, float yaw, float pitch) {

    /** Создаёт локацию с нулевыми углами поворота — удобно для YAML-конфигов. */
    @Contract("_, _, _, _ -> new")
    public static @NotNull BossLocation of(@Nullable String worldName, double x, double y, double z) {
        return new BossLocation(worldName, x, y, z, 0F, 0F);
    }

    /** @return {@code null}, если мир не загружен или имя мира не задано. */
    public @Nullable Location toBukkit() {
        if (worldName == null) {
            return null;
        }
        var world = Bukkit.getWorld(worldName);
        if (world == null) {
            return null;
        }
        return new Location(world, x, y, z, yaw, pitch);
    }
}
