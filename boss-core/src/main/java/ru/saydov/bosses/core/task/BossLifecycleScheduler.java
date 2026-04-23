package ru.saydov.bosses.core.task;

import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import ru.saydov.bosses.core.ability.AbilityExecutor;
import ru.saydov.bosses.core.boss.BossEntityIndex;
import ru.saydov.bosses.api.boss.ManagedBoss;
import ru.saydov.bosses.api.registry.ManagedBossRegistry;

/**
 * Главный тик-цикл для всех боссов.
 *
 * <p>Диспетчер статусов: для WAITING — передаёт управление {@link WaitingHologramManager}
 * и при обнулении таймера дёргает {@link BossSpawner}; для ALIVE — запускает
 * прогон умений через {@link AbilityExecutor}.
 *
 * <p>Создание сущности, голограммы и чистка индекса при остановке — сознательно
 * вынесены в отдельные сервисы, чтобы оставить в планировщике только план.
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class BossLifecycleScheduler {

    private static final long TICK_INTERVAL = 1L;

    private final Plugin plugin;
    private final ManagedBossRegistry registry;
    private final BossEntityIndex bossIndex;
    private final AbilityExecutor abilityExecutor;
    private final BossSpawner spawner;
    private final WaitingHologramManager waitingHolograms;

    private BukkitTask task;

    /** Идемпотентен. */
    public void start() {
        if (task != null) {
            return;
        }

        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, TICK_INTERVAL, TICK_INTERVAL);
        registry.managedBosses().forEach(waitingHolograms::installIfWaiting);
    }

    /** Снимает регистрацию сущностей, чтобы после reload'а не осталось «призраков» в индексе. */
    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }

        waitingHolograms.removeAll();

        for (var boss : registry.managedBosses()) {
            var entity = boss.entity();
            if (entity == null) {
                continue;
            }

            bossIndex.unregister(entity.getUniqueId());
            if (!entity.isDead()) {
                entity.remove();
            }
        }
    }

    private void tick() {
        for (var boss : registry.managedBosses()) {
            switch (boss.status()) {
                case WAITING -> safeTickWaiting(boss);
                case ALIVE -> abilityExecutor.tick(boss);
            }
        }
    }

    private void safeTickWaiting(ManagedBoss boss) {
        try {
            tickWaiting(boss);
        } catch (RuntimeException e) {
            log.warn("Waiting tick failed for boss {}", boss.id().value(), e);
        }
    }

    private void tickWaiting(ManagedBoss boss) {
        waitingHolograms.tick(boss);
        if (boss.timeUntilSpawn().isZero()) {
            waitingHolograms.remove(boss);
            spawner.spawn(boss);
        }
    }
}
