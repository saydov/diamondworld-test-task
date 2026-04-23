package ru.saydov.bosses.api.util;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Поиск ближайшего игрока для заданной сущности.
 *
 * <p>Публичный SPI: реализуется плагином. Вынесен как интерфейс, чтобы
 * умения могли зависеть от абстракции (а значит, тестироваться) вместо
 * статического утилитного класса поверх {@code Bukkit.getOnlinePlayers()}.
 */
public interface PlayerLocator {

    /**
     * Ближайший игрок в пределах {@code rangeBlocks} блоков от источника в том же мире.
     *
     * @param source      сущность-источник; использует её мир и локацию
     * @param rangeBlocks радиус поиска в блоках
     * @return найденный игрок или {@code null}, если в радиусе никого нет
     */
    @Nullable Player nearest(@NotNull LivingEntity source, double rangeBlocks);
}
