package ru.saydov.bosses.api.damage;

import lombok.RequiredArgsConstructor;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;

import java.util.Set;

/**
 * Крупные категории урона поверх {@link DamageCause}. Позволяют выражать защиту
 * («зелья и стрелы») без привязки к конкретному enum Bukkit.
 */
@RequiredArgsConstructor
public enum DamageType {

    MELEE(Set.of(DamageCause.ENTITY_ATTACK, DamageCause.ENTITY_SWEEP_ATTACK)),
    PROJECTILE(Set.of(DamageCause.PROJECTILE)),
    POTION(Set.of(DamageCause.MAGIC, DamageCause.POISON)),
    EXPLOSION(Set.of(DamageCause.BLOCK_EXPLOSION, DamageCause.ENTITY_EXPLOSION)),
    FIRE(Set.of(DamageCause.FIRE, DamageCause.FIRE_TICK, DamageCause.LAVA, DamageCause.HOT_FLOOR, DamageCause.LIGHTNING)),
    FALL(Set.of(DamageCause.FALL, DamageCause.FLY_INTO_WALL)),
    OTHER(Set.of());

    private final Set<DamageCause> causes;

    public boolean matches(DamageCause cause) {
        return causes.contains(cause);
    }

    /** Возвращает {@link #OTHER} для неизвестных причин. */
    public static DamageType from(DamageCause cause) {
        for (var type : values()) {
            if (type != OTHER && type.matches(cause)) {
                return type;
            }
        }
        return OTHER;
    }
}
