package ru.saydov.bosses.plugin.boss;

import lombok.ToString;

import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import ru.saydov.bosses.api.ability.Ability;
import ru.saydov.bosses.api.boss.BossDefinition;
import ru.saydov.bosses.api.boss.BossId;
import ru.saydov.bosses.api.damage.DamageType;
import ru.saydov.bosses.api.util.PlayerLocator;
import ru.saydov.bosses.plugin.boss.ability.DashAbility;
import ru.saydov.bosses.plugin.boss.ability.RageAbility;

import com.google.inject.Inject;

import java.util.List;
import java.util.Set;

/**
 * Pillager + арбалет, фаза «ярости» с железным топором и рывком (п. 2.2 ТЗ).
 * Фазовое состояние живёт в {@link RageAbility}, {@link DashAbility} читает его через
 * {@link RageAbility#isActive(BossId)} — шаблон остаётся иммутабельным.
 */
@ToString
public final class RobberBossDefinition implements BossDefinition {

    public static final BossId ID = BossId.of("robber");

    private static final double KNOCKBACK_RESISTANCE = 1.0;
    private static final double ARMOR = 4.0;
    private static final int CROSSBOW_PIERCING_LEVEL = 4;
    private static final int CROSSBOW_MULTISHOT_LEVEL = 1;
    private static final Set<DamageType> DAMAGE_PROTECTIONS = Set.of();

    private final List<Ability> abilities;

    @Inject
    public RobberBossDefinition(PlayerLocator playerLocator) {
        var rageAbility = new RageAbility();
        var dashAbility = new DashAbility(rageAbility, playerLocator);
        this.abilities = List.of(rageAbility, dashAbility);
    }

    @Override
    public @NotNull BossId id() {
        return ID;
    }

    @Override
    public @NotNull EntityType entityType() {
        return EntityType.PILLAGER;
    }

    @Override
    public void applyEquipment(@NotNull EntityEquipment equipment) {
        var crossbow = new ItemStack(Material.CROSSBOW);
        crossbow.addUnsafeEnchantment(Enchantment.PIERCING, CROSSBOW_PIERCING_LEVEL);
        crossbow.addUnsafeEnchantment(Enchantment.MULTISHOT, CROSSBOW_MULTISHOT_LEVEL);

        equipment.clear();
        equipment.setItemInMainHand(crossbow);
        equipment.setItemInMainHandDropChance(0F);
    }

    @Override
    public void applyAttributes(@NotNull LivingEntity entity) {
        // Защита от отталкивания (п. 2.2.3) — через атрибут, не через отмену события.
        var knockbackResistance = entity.getAttribute(Attribute.GENERIC_KNOCKBACK_RESISTANCE);
        if (knockbackResistance != null) {
            knockbackResistance.setBaseValue(KNOCKBACK_RESISTANCE);
        }

        var armor = entity.getAttribute(Attribute.GENERIC_ARMOR);
        if (armor != null) {
            armor.setBaseValue(ARMOR);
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
