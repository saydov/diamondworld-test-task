package ru.saydov.bosses.api.registry;

import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.boss.Boss;
import ru.saydov.bosses.api.boss.BossDefinition;
import ru.saydov.bosses.api.boss.BossId;

/**
 * Публичный реестр боссов: регистрация шаблонов и создание живых экземпляров.
 *
 * <p>Функциональный плагин регистрирует свои {@link BossDefinition} один раз при
 * загрузке — система автоматически поднимает состояния, запускает таймеры спавна
 * и обрабатывает события.
 *
 * <p><b>Внутренний доступ</b> для планировщика и слушателей (итерация по управляемым
 * экземплярам) выделен в отдельный SPI {@link ManagedBossRegistry}.
 *
 * @see BossDefinition
 * @see Boss
 */
public interface BossRegistry {

    /**
     * Регистрирует новый шаблон босса.
     *
     * <p>После регистрации система самостоятельно создаёт живой экземпляр {@link Boss}
     * в состоянии {@link ru.saydov.bosses.api.boss.BossStatus#WAITING} и запускает
     * отсчёт до первого спавна.
     *
     * @param definition шаблон для регистрации; не {@code null}
     * @throws IllegalArgumentException если босс с таким {@link BossId} уже зарегистрирован
     * @throws IllegalStateException    если в конфигурации нет секции под этот id
     */
    void register(@NotNull BossDefinition definition);
}
