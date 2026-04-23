package ru.saydov.bosses.api.boss;

import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.ability.Ability;
import ru.saydov.bosses.api.damage.DamageType;

import java.util.List;
import java.util.Set;

/**
 * Иммутабельный шаблон босса — программная часть (тип сущности, экипировка, атрибуты,
 * умения, защиты). Параметры из конфига (имя, локация, HP, урон) — в {@link ru.saydov.bosses.api.config.BossConfig}.
 *
 * <p>Регистрируется один раз при загрузке плагина через {@link ru.saydov.bosses.api.registry.BossRegistry#register}.
 * Реализации должны быть потокобезопасными — реестр не поддерживает перерегистрацию в runtime.
 */
public interface BossDefinition {

    @NotNull BossId id();

    /** Должен быть {@link LivingEntity}-совместимым. */
    @NotNull EntityType entityType();

    /** Вызывается после спавна сущности; реализация должна блокировать выпадение через {@code setDropChance}. */
    void applyEquipment(@NotNull EntityEquipment equipment);

    /** Настройка атрибутов кроме max HP / attack damage (их ставит система из конфига). */
    void applyAttributes(@NotNull LivingEntity entity);

    /** Проверяются каждый тик в порядке появления в списке. */
    @NotNull List<Ability> abilities();

    /** Урон этих категорий отменяется до применения. */
    @NotNull Set<DamageType> damageProtections();
}
