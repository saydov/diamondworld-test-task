package ru.saydov.bosses.api.registry;

import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.boss.ManagedBoss;

import java.util.Collection;

/**
 * Внутренний SPI-доступ к коллекции управляемых экземпляров босса.
 *
 * <p>Отделён от публичного {@link BossRegistry}, чтобы потребители API
 * получали только read-only {@link ru.saydov.bosses.api.boss.Boss}, а
 * инфраструктурные компоненты (планировщик, слушатели) получали
 * {@link ManagedBoss} с мутаторами.
 *
 * <p>Обе привязки указывают на один и тот же singleton реестра — см. Guice-модуль.
 */
public interface ManagedBossRegistry {

    /**
     * Возвращает снимок управляемых экземпляров босса.
     *
     * <p>Итерация безопасна; порядок не гарантирован. Возвращаемая коллекция —
     * defensive-копия: мутация её не влияет на реестр, но мутаторы отдельных
     * {@link ManagedBoss} меняют реальное состояние босса.
     *
     * @return копия всех управляемых боссов; пустая, если реестр пуст
     */
    @NotNull Collection<ManagedBoss> managedBosses();
}
