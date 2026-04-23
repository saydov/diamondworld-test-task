package ru.saydov.bosses.api.boss.value;

import java.util.UUID;

/**
 * Вклад одного игрока в урон по боссу — иммутабельный снимок.
 *
 * <p>Публикуется из {@link ru.saydov.bosses.api.combat.CombatTracker#listTop(int)},
 * попадает в {@link ru.saydov.bosses.api.model.BossKill}, в {@code BossDeathEvent}
 * и в БД. UUID хранится отдельно от ника — на случай переименования игрока
 * между сражением и чтением записи из хранилища.
 *
 * <p>Накопление урона во время боя выполняется мутабельным аккумулятором внутри
 * {@link ru.saydov.bosses.api.combat.CombatTracker}; {@code PlayerDamage} материализуется
 * только в момент снятия снимка.
 */
public record PlayerDamage(UUID playerId, String playerName, double damage) {
}
