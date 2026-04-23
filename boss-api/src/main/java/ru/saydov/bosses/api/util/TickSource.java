package ru.saydov.bosses.api.util;

/**
 * Источник текущего серверного тика. Абстракция над {@code Bukkit.getCurrentTick()}
 * нужна, чтобы умения и сервисы зависели от значения тика, а не от статического
 * API Bukkit — это делает их тестируемыми.
 */
@FunctionalInterface
public interface TickSource {

    /** Текущий серверный тик (монотонно возрастающий). */
    long currentTick();
}
