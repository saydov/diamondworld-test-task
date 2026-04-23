package ru.saydov.bosses.api.ability;

import org.jetbrains.annotations.NotNull;

/**
 * Умение босса — пара «триггер + тело». Система проверяет {@link #trigger()} каждый тик и
 * на совпадении вызывает {@link #execute}. Stateful-данные (кулдауны, фазы) живут либо
 * внутри триггера, либо в самом умении; {@link #onSpawn}/{@link #onDeath} дают хуки для сброса.
 */
public interface Ability {

    /** Имя для логов; по умолчанию — simple name класса. */
    default @NotNull String name() {
        return getClass().getSimpleName();
    }

    @NotNull AbilityTrigger trigger();

    /** Вызывается из главного потока; сущность босса может быть {@code null}. */
    void execute(@NotNull AbilityContext context);

    /** Хук сброса фазового state перед новой жизнью босса. */
    default void onSpawn(@NotNull AbilityContext context) {
    }

    /** Хук после смерти; сущность ещё доступна через {@link AbilityContext#boss()}. */
    default void onDeath(@NotNull AbilityContext context) {
    }
}
