package ru.saydov.bosses.plugin.boss.ability;

import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.ability.Ability;
import ru.saydov.bosses.api.ability.AbilityContext;
import ru.saydov.bosses.api.ability.AbilityTrigger;
import ru.saydov.bosses.api.ability.trigger.HealthThresholdAbilityTrigger;

/**
 * «Ярость» (п. 2.2.4.1) — однократно при HP ≤ 50% меняет арбалет на железный топор.
 * Фазовый флаг {@link #isActive()} читает {@link DashAbility} для разрешения рывка.
 * Босс данного определения всегда один, поэтому флаг — boolean, а не Set.
 */
public final class RageAbility implements Ability {

    private static final double HEALTH_THRESHOLD_RATIO = 0.5;

    private final HealthThresholdAbilityTrigger trigger = new HealthThresholdAbilityTrigger(HEALTH_THRESHOLD_RATIO);

    @Getter
    private boolean active;

    @Override
    public @NotNull AbilityTrigger trigger() {
        return trigger;
    }

    @Override
    public void execute(@NotNull AbilityContext context) {
        var bossEntity = context.boss().entity();
        if (bossEntity == null) {
            return;
        }
        var equipment = bossEntity.getEquipment();
        if (equipment == null) {
            return;
        }
        equipment.setItemInMainHand(new ItemStack(Material.IRON_AXE));
        equipment.setItemInMainHandDropChance(0F);
        active = true;
    }

    /** Сбрасывает флаг и порог, чтобы новая жизнь снова могла зажечь фазу. */
    @Override
    public void onSpawn(@NotNull AbilityContext context) {
        active = false;
        trigger.reset();
    }
}
