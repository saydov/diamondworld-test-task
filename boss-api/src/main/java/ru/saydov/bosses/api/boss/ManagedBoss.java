package ru.saydov.bosses.api.boss;

import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.combat.CombatTracker;

/**
 * Internal-SPI поверх {@link Boss} с операциями перехода жизненного цикла.
 *
 * <p>Видим только инфраструктурному коду (планировщик, слушатели событий).
 * Публичные потребители работают с {@link Boss} — это защищает от случайной
 * мутации через фасад. Переходы выражены атомарными методами вместо открытых
 * setter'ов, чтобы инварианты состояния не расходились со статусом.
 */
public interface ManagedBoss extends Boss {

    /**
     * Атомарно переводит босса в {@link BossStatus#ALIVE}: запоминает живую сущность
     * и выставляет статус. Вызывается один раз при появлении босса в мире.
     */
    void spawn(@NotNull LivingEntity entity);

    /**
     * Атомарно переводит босса в {@link BossStatus#WAITING}: сбрасывает сущность,
     * ставит свежий трекер для следующего боя и фиксирует время смерти
     * (для отсчёта респавна).
     */
    void markDead(@NotNull CombatTracker freshTracker);
}
