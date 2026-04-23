package ru.saydov.bosses.api.hologram;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Многострочная голограмма с per-player плейсхолдерами.
 *
 * <p>Жизненный цикл: {@link #setLines} → {@link #spawn} → {@link #tick} (каждый серверный тик,
 * реализация сама троттлит частоту рендера) → {@link #remove}.
 */
public interface Hologram {

    /** Идемпотентен: повторный вызов перед-пересоздаёт сущности в новой точке. */
    void spawn(@NotNull Location location);

    /** Безопасен для повторного вызова. */
    void remove();

    void setLines(@NotNull List<HologramLine> lines);

    /** Вызывается каждый серверный тик; реализация решает, когда реально рассылать обновления. */
    void tick();
}
