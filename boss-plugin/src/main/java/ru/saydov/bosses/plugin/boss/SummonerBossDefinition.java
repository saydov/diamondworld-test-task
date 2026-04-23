package ru.saydov.bosses.plugin.boss;

import com.google.inject.Inject;
import lombok.ToString;

import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import ru.saydov.bosses.api.ability.Ability;
import ru.saydov.bosses.api.boss.BossDefinition;
import ru.saydov.bosses.api.boss.BossId;
import ru.saydov.bosses.api.damage.DamageType;
import ru.saydov.bosses.api.locale.Localization;
import ru.saydov.bosses.api.util.PlayerLocator;
import ru.saydov.bosses.plugin.boss.ability.ArmamentAbility;
import ru.saydov.bosses.plugin.boss.ability.SummonZombiesAbility;

import java.util.List;
import java.util.Set;

/**
 * Зомби с костью, призывает маленьких зомби, раз в 10 мин одевается в броню (п. 2.1 ТЗ).
 * Ограничение таргетинга («игроки + помощники», п. 2.1.5) реализовано в
 * {@link ru.saydov.bosses.plugin.listener.SummonerTargetListener}.
 * Фазовое состояние фазы бронирования — в {@link ArmamentAbility}.
 */
@ToString
public final class SummonerBossDefinition implements BossDefinition {

    public static final BossId ID = BossId.of("summoner");

    private static final double MOVEMENT_SPEED = 0.28;
    private static final double ARMOR = 6.0;
    private static final Set<DamageType> DAMAGE_PROTECTIONS = Set.of(DamageType.POTION, DamageType.PROJECTILE);

    private final List<Ability> abilities;

    @Inject
    public SummonerBossDefinition(Plugin plugin, Localization localization, PlayerLocator playerLocator) {
        var armamentAbility = new ArmamentAbility(plugin);
        var summonAbility = new SummonZombiesAbility(localization, armamentAbility, playerLocator);
        this.abilities = List.of(summonAbility, armamentAbility);
    }

    @Override
    public @NotNull BossId id() {
        return ID;
    }

    @Override
    public @NotNull EntityType entityType() {
        return EntityType.ZOMBIE;
    }

    @Override
    public void applyEquipment(@NotNull EntityEquipment equipment) {
        equipment.clear();
        equipment.setItemInMainHand(new ItemStack(Material.BONE));
        equipment.setItemInMainHandDropChance(0F);
    }

    @Override
    public void applyAttributes(@NotNull LivingEntity entity) {
        var speed = entity.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED);
        if (speed != null) {
            speed.setBaseValue(MOVEMENT_SPEED);
        }

        var armor = entity.getAttribute(Attribute.GENERIC_ARMOR);
        if (armor != null) {
            armor.setBaseValue(ARMOR);
        }

        if (entity instanceof Zombie zombie) {
            zombie.setShouldBurnInDay(false);
        }
    }

    @Override
    public @NotNull List<Ability> abilities() {
        return abilities;
    }

    @Override
    public @NotNull Set<DamageType> damageProtections() {
        return DAMAGE_PROTECTIONS;
    }
}
