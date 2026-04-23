package ru.saydov.bosses.api.hologram;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Одна строка голограммы — функция «зритель → компонент». Реализация не должна делать I/O
 * и тяжёлые вычисления: вызывается на каждого зрителя на каждом обновлении.
 */
@FunctionalInterface
public interface HologramLine {

    @NotNull Component renderFor(@NotNull Player viewer);
}
