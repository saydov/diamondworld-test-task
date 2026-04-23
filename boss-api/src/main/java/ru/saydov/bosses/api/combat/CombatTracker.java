package ru.saydov.bosses.api.combat;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.boss.value.PlayerDamage;

import java.util.*;

/**
 * Трекер урона по боссу за одно сражение.
 *
 * <p>Накапливает суммарный урон от каждого игрока, ударившего босса, с момента
 * появления и до смерти. После смерти {@link #listTop(int)} возвращает топ-N
 * игроков в виде иммутабельных {@link PlayerDamage} для записи в БД и оповещения
 * в чат.
 *
 * <p>Внутри использует мутабельный аккумулятор — {@link PlayerDamage} не аллоцируется
 * на каждый удар, а собирается только при снятии снимка. Не потокобезопасен:
 * рассчитан на использование из главного потока сервера.
 *
 * @see PlayerDamage
 */
public final class CombatTracker {

    private final Map<UUID, Accumulator> contributions = new HashMap<>();

    /**
     * Регистрирует урон от игрока, суммируя его с предыдущими записями.
     *
     * <p>Неположительный урон игнорируется — это случай, когда стандартный обработчик
     * Bukkit передал отрицательное или нулевое значение (хил, отмена).
     *
     * @param player игрок-источник урона; не {@code null}
     * @param damage величина нанесённого урона; неположительные значения игнорируются
     */
    public void registerDamage(@NotNull Player player, double damage) {
        if (damage <= 0) {
            return;
        }

        var existing = contributions.get(player.getUniqueId());
        if (existing == null) {
            contributions.put(player.getUniqueId(), Accumulator.of(player.getName(), damage));
        } else {
            existing.add(damage);
        }
    }

    /**
     * Возвращает топ-N игроков по сумме нанесённого урона.
     *
     * <p>Сортировка идёт по убыванию суммарного урона. Если игроков меньше {@code limit} —
     * возвращается всё, что есть. Возвращаемый список иммутабельный.
     *
     * @param limit максимальное число записей; должен быть положительным
     * @return топ-N в порядке убывания урона; возможно пустой
     * @throws IllegalArgumentException если {@code limit <= 0}
     */
    public @NotNull List<PlayerDamage> listTop(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("Invalid top limit: " + limit);
        }

        return contributions.entrySet().stream()
                .map(entry -> new PlayerDamage(entry.getKey(), entry.getValue().name, entry.getValue().damage))
                .sorted(Comparator.comparingDouble(PlayerDamage::damage).reversed())
                .limit(limit)
                .toList();
    }

    @AllArgsConstructor(access = AccessLevel.PRIVATE, staticName = "of")
    private static final class Accumulator {
        private final String name;
        private double damage;

        void add(double delta) {
            damage += delta;
        }
    }
}
