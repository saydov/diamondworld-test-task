package ru.saydov.bosses.core.registry;

import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;

import org.jetbrains.annotations.NotNull;

import ru.saydov.bosses.api.boss.BossDefinition;
import ru.saydov.bosses.api.boss.BossId;
import ru.saydov.bosses.api.boss.BossStatus;
import ru.saydov.bosses.api.boss.ManagedBoss;
import ru.saydov.bosses.api.combat.CombatTracker;
import ru.saydov.bosses.api.config.BossesConfig;
import ru.saydov.bosses.api.registry.BossRegistry;
import ru.saydov.bosses.api.registry.ManagedBossRegistry;
import ru.saydov.bosses.core.boss.DefaultBoss;

import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * In-memory реализация реестра боссов на основе {@link HashMap}.
 *
 * <p>Регистрирует шаблон, читает соответствующую конфигурацию и создаёт
 * живой экземпляр {@link DefaultBoss} в состоянии ожидания. Ответственность
 * за переходы между состояниями и спавн в мире лежит на планировщике
 * {@link ru.saydov.bosses.core.task.BossLifecycleScheduler}.
 *
 * <p>Реестр работает из главного потока сервера и не предполагает динамической
 * перерегистрации в runtime — состояние живёт только в памяти процесса сервера
 * и пересобирается при каждом запуске плагина.
 *
 * @see BossRegistry
 */
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class InMemoryBossRegistry implements BossRegistry, ManagedBossRegistry {

    private final BossesConfig config;

    private final Map<BossId, DefaultBoss> bosses = new HashMap<>();

    /**
     * Регистрирует новый шаблон босса и создаёт связанный с ним живой экземпляр.
     *
     * <p>Читает соответствующую секцию конфигурации; если её нет — бросает
     * {@link IllegalStateException}. Свежий экземпляр {@link DefaultBoss}
     * сразу попадает в состояние {@link BossStatus#WAITING} с заполненным
     * {@code lastDeathAt} — это запускает обратный отсчёт первого появления.
     *
     * @param definition шаблон для регистрации; не {@code null}
     * @throws IllegalArgumentException если босс с таким {@link BossId} уже есть
     * @throws IllegalStateException    если в конфигурации нет секции под этот id
     */
    @Override
    public void register(@NotNull BossDefinition definition) {
        if (bosses.containsKey(definition.id())) {
            throw new IllegalArgumentException("Duplicate boss: " + definition.id().value());
        }

        config.boss(definition.id())
                .orElseThrow(() -> new IllegalStateException("Missing config for boss: " + definition.id().value()));

        var boss = DefaultBoss.builder()
                .id(definition.id())
                .definition(definition)
                .config(config)
                .status(BossStatus.WAITING)
                .combatTracker(new CombatTracker())
                .lastDeathAt(Instant.now())
                .build();
        bosses.put(definition.id(), boss);
    }

    @Override
    public @NotNull Collection<ManagedBoss> managedBosses() {
        return List.copyOf(bosses.values());
    }
}
