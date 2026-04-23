package ru.saydov.bosses.core.ability;

import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.saydov.bosses.api.ability.AbilityContext;
import ru.saydov.bosses.api.boss.Boss;
import ru.saydov.bosses.api.boss.BossStatus;
import ru.saydov.bosses.api.damage.DamageType;
import ru.saydov.bosses.api.util.TickSource;

/**
 * Прогон цикла умений одного босса. Вызывается из планировщика (каждый тик на живого
 * босса, {@code damageType=null}) и реактивно из damage-листенера
 * ({@code damageType != null}) — последняя ветка реализует триггер «определённый тип урона»
 * (п. 1.4 ТЗ).
 *
 * <p>Исключение в одном умении логируется и не прерывает остальные.
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class AbilityExecutor {

    private final TickSource tickSource;

    /** Регулярный тик из планировщика: у контекста нет {@code lastDamageType}. */
    public void tick(@NotNull Boss boss) {
        run(boss, null);
    }

    /** Реактивный прогон из damage-листенера: активирует триггеры {@link DamageType}. */
    public void onDamage(@NotNull Boss boss, @NotNull DamageType damageType) {
        run(boss, damageType);
    }

    private void run(@NotNull Boss boss, @Nullable DamageType damageType) {
        if (boss.status() != BossStatus.ALIVE || boss.entity() == null) {
            return;
        }

        var context = AbilityContext.of(boss, damageType, tickSource.currentTick());

        for (var ability : boss.definition().abilities()) {
            try {
                if (!ability.trigger().test(context)) {
                    continue;
                }
                ability.execute(context);
            } catch (RuntimeException e) {
                log.warn("Ability {} of boss {} failed", ability.name(), boss.id().value(), e);
            }
        }
    }
}
