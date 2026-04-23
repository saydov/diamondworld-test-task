package ru.saydov.bosses.api.ability.trigger;

import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.ability.AbilityContext;
import ru.saydov.bosses.api.ability.AbilityTrigger;
import ru.saydov.bosses.api.damage.DamageType;

/**
 * Реактивный триггер — срабатывает, если {@link AbilityContext#lastDamageType()} совпадает
 * с ожидаемой категорией. Заполняется системой только в damage-листенере, поэтому
 * трипается ровно раз на удар.
 *
 * <p>Реализует третий тип триггера по пункту 1.4 ТЗ: «Определённому типу урона».
 */
@RequiredArgsConstructor
public final class DamageTypeAbilityTrigger implements AbilityTrigger {

    private final DamageType expectedType;

    @Override
    public boolean test(@NotNull AbilityContext context) {
        return context.lastDamageType() == expectedType;
    }
}
