package ru.saydov.bosses.core.task;

import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.LivingEntity;
import org.bukkit.plugin.PluginManager;
import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.ability.AbilityContext;
import ru.saydov.bosses.core.boss.BossEntityIndex;
import ru.saydov.bosses.api.boss.ManagedBoss;
import ru.saydov.bosses.api.config.BossConfig;
import ru.saydov.bosses.api.config.BossesConfig;
import ru.saydov.bosses.api.event.BossSpawnEvent;
import ru.saydov.bosses.api.util.MiniMessageFormat;
import ru.saydov.bosses.api.util.TickSource;

/**
 * Появление босса в мире. Создаёт {@link LivingEntity}, применяет экипировку,
 * атрибуты, отображаемое имя из конфига; регистрирует сущность в {@link BossEntityIndex};
 * публикует {@link BossSpawnEvent}; вызывает {@code onSpawn}-хуки умений.
 *
 * <p>Вынесено из {@code BossLifecycleScheduler} для изоляции ответственностей:
 * планировщик только решает «пора спавнить», спавнер знает «как именно».
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class BossSpawner {

    private final BossesConfig config;
    private final BossEntityIndex bossIndex;
    private final PluginManager pluginManager;
    private final TickSource tickSource;

    /**
     * Спавнит босса в точке из актуального конфига. При отсутствии мира — no-op
     * с предупреждением; при невалидном {@link org.bukkit.entity.EntityType} — удаляет
     * созданную сущность и бросает {@link IllegalStateException}.
     */
    public void spawn(@NotNull ManagedBoss boss) {
        var location = boss.spawnLocation().toBukkit();
        if (location == null) {
            log.warn("Cannot spawn boss {} - world not loaded", boss.id().value());
            return;
        }

        var living = spawnLivingEntity(boss, location);
        applyDefinition(boss, living);
        applyConfigAttributes(boss, living);
        applyDisplayName(boss, living);

        promoteToAlive(boss, living);
        notifyAbilitiesOnSpawn(boss);
        pluginManager.callEvent(new BossSpawnEvent(boss));

        log.info("Boss {} spawned at {}", boss.id().value(), location);
    }

    private LivingEntity spawnLivingEntity(ManagedBoss boss, Location location) {
        var entityType = boss.definition().entityType();
        var entity = location.getWorld().spawnEntity(location, entityType);

        if (!(entity instanceof LivingEntity living)) {
            entity.remove();
            throw new IllegalStateException("Entity type not living: " + entityType.name());
        }

        return living;
    }

    private void applyDefinition(ManagedBoss boss, LivingEntity living) {
        var definition = boss.definition();
        var equipment = living.getEquipment();
        if (equipment != null) {
            definition.applyEquipment(equipment);
        }
        definition.applyAttributes(living);
    }

    private void applyConfigAttributes(ManagedBoss boss, LivingEntity entity) {
        config.boss(boss.id()).ifPresent(bossConfig -> {
            var maxHealthAttr = entity.getAttribute(Attribute.GENERIC_MAX_HEALTH);
            if (maxHealthAttr != null) {
                maxHealthAttr.setBaseValue(bossConfig.maxHealth());
                entity.setHealth(bossConfig.maxHealth());
            }

            var damage = entity.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE);
            if (damage != null) {
                damage.setBaseValue(bossConfig.baseDamage());
            }
        });
    }

    private void applyDisplayName(ManagedBoss boss, LivingEntity living) {
        config.boss(boss.id()).map(BossConfig::displayName)
                .ifPresent(name -> living.customName(MiniMessageFormat.parse(name)));
        living.setCustomNameVisible(true);
    }

    private void promoteToAlive(ManagedBoss boss, LivingEntity living) {
        boss.spawn(living);
        bossIndex.register(living.getUniqueId(), boss);
    }

    private void notifyAbilitiesOnSpawn(ManagedBoss boss) {
        var context = AbilityContext.tick(boss, tickSource.currentTick());

        for (var ability : boss.definition().abilities()) {
            try {
                ability.onSpawn(context);
            } catch (RuntimeException e) {
                log.warn("Ability {} of boss {} failed onSpawn hook",
                        ability.name(), boss.id().value(), e);
            }
        }
    }
}
