package ru.saydov.bosses.api.ability;

import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.ability.trigger.CooldownAbilityTrigger;
import ru.saydov.bosses.api.ability.trigger.DamageTypeAbilityTrigger;
import ru.saydov.bosses.api.ability.trigger.HealthThresholdAbilityTrigger;
import ru.saydov.bosses.api.damage.DamageType;

import java.time.Duration;

/**
 * Условие срабатывания умения — проверяется каждый тик для живого босса и реактивно
 * из damage-листенера. Поддерживает три типа триггеров по пункту 1.4 ТЗ: по времени,
 * по оставшемуся здоровью, по типу урона. Типичные триггеры stateful (хранят время
 * последнего срабатывания, флаг фазы и т.п.) — строятся через статические фабрики ниже.
 */
@FunctionalInterface
public interface AbilityTrigger {

    boolean test(@NotNull AbilityContext context);

    /** Срабатывает не чаще раза в {@code interval}. */
    static @NotNull AbilityTrigger cooldown(@NotNull Duration interval) {
        return new CooldownAbilityTrigger(interval);
    }

    /** Однократно при первом пересечении доли HP от максимума (в диапазоне (0, 1)). */
    static @NotNull AbilityTrigger healthBelow(double thresholdRatio) {
        return new HealthThresholdAbilityTrigger(thresholdRatio);
    }

    /** Раз на каждый удар указанной категории — контекст приходит из damage-листенера. */
    static @NotNull AbilityTrigger onDamageType(@NotNull DamageType damageType) {
        return new DamageTypeAbilityTrigger(damageType);
    }
}
