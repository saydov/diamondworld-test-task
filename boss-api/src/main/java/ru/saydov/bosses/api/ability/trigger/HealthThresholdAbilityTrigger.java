package ru.saydov.bosses.api.ability.trigger;

import lombok.RequiredArgsConstructor;
import org.bukkit.attribute.Attribute;
import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.ability.AbilityContext;
import ru.saydov.bosses.api.ability.AbilityTrigger;

/**
 * Однократный триггер: срабатывает при первом пересечении доли HP от максимума;
 * после {@link #reset} готов сработать снова (вызывается из {@code onSpawn}).
 */
@RequiredArgsConstructor
public final class HealthThresholdAbilityTrigger implements AbilityTrigger {

    private final double thresholdRatio;
    private boolean alreadyTriggered;

    @Override
    public boolean test(@NotNull AbilityContext context) {
        if (alreadyTriggered) {
            return false;
        }
        var entity = context.boss().entity();
        if (entity == null) {
            return false;
        }
        var maxHealthAttr = entity.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        if (maxHealthAttr == null) {
            return false;
        }
        var ratio = entity.getHealth() / maxHealthAttr.getValue();
        if (ratio <= thresholdRatio) {
            alreadyTriggered = true;
            return true;
        }
        return false;
    }

    public void reset() {
        alreadyTriggered = false;
    }
}
