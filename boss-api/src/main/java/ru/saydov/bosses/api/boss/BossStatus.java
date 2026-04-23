package ru.saydov.bosses.api.boss;

/**
 * Жизненный цикл босса: {@link #WAITING} ↔ {@link #ALIVE}.
 * В {@link #WAITING} отображается голограмма обратного отсчёта; в {@link #ALIVE} сущность
 * присутствует в мире и обрабатываются умения и урон.
 */
public enum BossStatus {
    WAITING,
    ALIVE,
}
