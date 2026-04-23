package ru.saydov.bosses.plugin.boss.ability;

import lombok.RequiredArgsConstructor;

import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

import ru.saydov.bosses.api.ability.Ability;
import ru.saydov.bosses.api.ability.AbilityContext;
import ru.saydov.bosses.api.ability.AbilityTrigger;
import ru.saydov.bosses.api.ability.trigger.CooldownAbilityTrigger;
import ru.saydov.bosses.api.util.PlayerLocator;

import java.time.Duration;

/**
 * «Рывок» (п. 2.2.4.2) — «Сила II» + импульс к ближайшему игроку, раз в минуту,
 * только в фазе ярости ({@link RageAbility#isActive()}).
 */
@RequiredArgsConstructor
public final class DashAbility implements Ability {

    private static final int STRENGTH_AMPLIFIER = 1;
    private static final int STRENGTH_DURATION_TICKS = 20 * 6;
    private static final double DASH_HORIZONTAL_STRENGTH = 1.6;
    private static final double DASH_VERTICAL_STRENGTH = 0.4;
    private static final double SCAN_RANGE_BLOCKS = 24.0;

    private final RageAbility rageAbility;
    private final PlayerLocator playerLocator;
    private final CooldownAbilityTrigger cooldown = new CooldownAbilityTrigger(Duration.ofMinutes(1));
    private final AbilityTrigger trigger = this::shouldTrigger;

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

        var target = playerLocator.nearest(bossEntity, SCAN_RANGE_BLOCKS);
        if (target == null) {
            return;
        }

        bossEntity.addPotionEffect(new PotionEffect(
                PotionEffectType.INCREASE_DAMAGE, STRENGTH_DURATION_TICKS, STRENGTH_AMPLIFIER, true, true));

        var direction = target.getLocation().toVector().subtract(bossEntity.getLocation().toVector());
        if (direction.lengthSquared() == 0) {
            return;
        }

        var velocity = direction.normalize().multiply(DASH_HORIZONTAL_STRENGTH).setY(DASH_VERTICAL_STRENGTH);
        bossEntity.setVelocity(velocity);
    }

    /** Сбрасывает cooldown, иначе после респавна рывок сработает мгновенно. */
    @Override
    public void onSpawn(@NotNull AbilityContext context) {
        cooldown.reset();
    }

    private boolean shouldTrigger(AbilityContext context) {
        if (!rageAbility.isActive()) {
            return false;
        }
        return cooldown.test(context);
    }
}
