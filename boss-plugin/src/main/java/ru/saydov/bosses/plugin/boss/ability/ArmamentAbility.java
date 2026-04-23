package ru.saydov.bosses.plugin.boss.ability;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import ru.saydov.bosses.api.ability.Ability;
import ru.saydov.bosses.api.ability.AbilityContext;
import ru.saydov.bosses.api.ability.AbilityTrigger;
import ru.saydov.bosses.api.ability.trigger.CooldownAbilityTrigger;

import java.time.Duration;

/**
 * «Вооружение» (п. 2.1.4.2) — раз в 10 мин меняет кость на меч + кожаную броню на 5 мин,
 * отталкивает игроков в радиусе 4 блоков. Фазовый флаг {@link #isActive()} читает
 * {@link SummonZombiesAbility} для удлинения своего кулдауна. Босс данного
 * определения всегда один, поэтому флаг — boolean, а не Set.
 */
@RequiredArgsConstructor
public final class ArmamentAbility implements Ability {

    private static final long ARMAMENT_DURATION_TICKS = 20L * 60L * 5L;
    private static final double KNOCKBACK_RANGE_BLOCKS = 4.0;
    private static final double KNOCKBACK_STRENGTH = 1.5;
    private static final double KNOCKBACK_VERTICAL = 0.6;
    private static final int PROTECTION_LEVEL = 4;
    private static final int SHARPNESS_LEVEL = 5;

    private final Plugin plugin;
    private final CooldownAbilityTrigger cooldown = new CooldownAbilityTrigger(Duration.ofMinutes(10));

    /** Читается из {@link SummonZombiesAbility}, чтобы удлинить кулдаун призыва до 3 мин. */
    @Getter
    private boolean active;

    @Override
    public @NotNull AbilityTrigger trigger() {
        return cooldown;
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

        equipBattleSet(equipment);
        knockNearbyPlayers(bossEntity);
        active = true;

        Bukkit.getScheduler().runTaskLater(plugin, () -> revertEquipment(bossEntity), ARMAMENT_DURATION_TICKS);
    }

    /** Сбрасывает фазу и таймер при респавне босса. */
    @Override
    public void onSpawn(@NotNull AbilityContext context) {
        active = false;
        cooldown.reset();
    }

    private void equipBattleSet(EntityEquipment equipment) {
        var helmet = enchanted(new ItemStack(Material.LEATHER_HELMET));
        var chestplate = enchanted(new ItemStack(Material.LEATHER_CHESTPLATE));
        var leggings = enchanted(new ItemStack(Material.LEATHER_LEGGINGS));
        var boots = enchanted(new ItemStack(Material.LEATHER_BOOTS));
        var sword = new ItemStack(Material.STONE_SWORD);
        sword.addUnsafeEnchantment(Enchantment.DAMAGE_ALL, SHARPNESS_LEVEL);
        equipment.setHelmet(helmet);
        equipment.setChestplate(chestplate);
        equipment.setLeggings(leggings);
        equipment.setBoots(boots);
        equipment.setItemInMainHand(sword);
    }

    private static ItemStack enchanted(ItemStack armor) {
        armor.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, PROTECTION_LEVEL);
        return armor;
    }

    private static void knockNearbyPlayers(LivingEntity boss) {
        var origin = boss.getLocation();
        var rangeSquared = KNOCKBACK_RANGE_BLOCKS * KNOCKBACK_RANGE_BLOCKS;

        for (var player : boss.getWorld().getPlayers()) {
            if (player.getLocation().distanceSquared(origin) <= rangeSquared) {
                pushAway(player, origin);
            }
        }
    }

    private static void pushAway(Player player, Location origin) {
        var direction = player.getLocation().toVector().subtract(origin.toVector());
        if (direction.lengthSquared() == 0) {
            direction = new Vector(0, 0, 1);
        }

        var velocity = direction.normalize().multiply(KNOCKBACK_STRENGTH).setY(KNOCKBACK_VERTICAL);
        player.setVelocity(velocity);
    }

    private void revertEquipment(LivingEntity bossEntity) {
        if (bossEntity.isDead()) {
            active = false;
            return;
        }

        var equipment = bossEntity.getEquipment();
        if (equipment != null) {
            equipment.clear();
            equipment.setItemInMainHand(new ItemStack(Material.BONE));
            equipment.setItemInMainHandDropChance(0F);
        }

        active = false;
    }
}
