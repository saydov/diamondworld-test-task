package ru.saydov.bosses.core.listener;

import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.plugin.PluginManager;

import ru.saydov.bosses.api.ability.AbilityContext;
import ru.saydov.bosses.core.boss.BossEntityIndex;
import ru.saydov.bosses.api.boss.ManagedBoss;
import ru.saydov.bosses.api.combat.CombatTracker;
import ru.saydov.bosses.api.event.BossDeathEvent;
import ru.saydov.bosses.api.exception.KillRepositoryException;
import ru.saydov.bosses.api.model.BossKill;
import ru.saydov.bosses.api.repository.BossKillRepository;
import ru.saydov.bosses.api.util.TickSource;

import java.time.Instant;

/**
 * Обработчик смерти босса на MONITOR-приоритете: сохранение в БД, {@link BossDeathEvent},
 * хуки {@code onDeath} умений и перевод босса в WAITING. Сбой записи в репозиторий
 * логируется, но не блокирует остальные шаги.
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class BossDeathListener implements Listener {

    private static final int TOP_DAMAGERS_LIMIT = 3;

    private final BossEntityIndex bossIndex;
    private final BossKillRepository killRepository;
    private final PluginManager pluginManager;
    private final TickSource tickSource;

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityDeath(EntityDeathEvent event) {
        var boss = bossIndex.findByEntity(event.getEntity());
        if (!(boss instanceof ManagedBoss managedBoss)) {
            return;
        }

        var topDamagers = managedBoss.combatTracker().listTop(TOP_DAMAGERS_LIMIT);
        var kill = BossKill.builder()
                .bossId(managedBoss.id())
                .killedAt(Instant.now())
                .topDamagers(topDamagers)
                .build();

        try {
            killRepository.save(kill);
        } catch (KillRepositoryException e) {
            log.error("Failed to persist kill record for boss {}", managedBoss.id().value(), e);
        }

        pluginManager.callEvent(new BossDeathEvent(managedBoss, topDamagers));
        notifyAbilitiesOnDeath(managedBoss);

        bossIndex.unregister(event.getEntity().getUniqueId());
        managedBoss.markDead(new CombatTracker());
    }

    private void notifyAbilitiesOnDeath(ManagedBoss boss) {
        var context = AbilityContext.tick(boss, tickSource.currentTick());

        for (var ability : boss.definition().abilities()) {
            try {
                ability.onDeath(context);
            } catch (RuntimeException e) {
                log.warn("Ability {} of boss {} failed onDeath hook",
                        ability.name(), boss.id().value(), e);
            }
        }
    }
}
