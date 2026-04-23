package ru.saydov.bosses.api.ability.trigger;

import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.ability.AbilityContext;
import ru.saydov.bosses.api.ability.AbilityTrigger;
import ru.saydov.bosses.api.util.TickUtil;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * Триггер-кулдаун: запоминает тик последнего срабатывания и возвращает {@code true}
 * не раньше чем через интервал, полученный от {@link #intervalSupplier}. Поддерживает
 * как фиксированный интервал (конструктор {@link #CooldownAbilityTrigger(Duration)}),
 * так и переменный, зависящий от состояния босса (конструктор
 * {@link #CooldownAbilityTrigger(Supplier)}) — например, удлинение кулдауна в фазе.
 *
 * <p>После {@link #reset} следующее срабатывание возможно только через полный
 * интервал от текущего момента.
 */
@RequiredArgsConstructor
public final class CooldownAbilityTrigger implements AbilityTrigger {

    private static final long NEVER_TRIGGERED = -1L;

    private final Supplier<Duration> intervalSupplier;
    private long lastTriggerTick = NEVER_TRIGGERED;

    /** Фиксированный интервал: кулдаун не меняется между срабатываниями. */
    public CooldownAbilityTrigger(@NotNull Duration interval) {
        this(() -> interval);
    }

    /**
     * Проверяет готовность и атомарно фиксирует срабатывание.
     *
     * <p><b>Важно:</b> метод мутирует внутренний счётчик (фиксирует {@code lastTriggerTick}),
     * поэтому звать его «просто для проверки» нельзя — кулдаун сбросится. Если нужно
     * составное условие («готов И фаза активна»), сначала проверить гард, потом вызвать
     * {@code test} только при намерении использовать срабатывание.
     *
     * @return {@code true} при успешной «покупке» срабатывания; {@code false} если
     *         интервал ещё не прошёл или это был первый вызов-инициализация
     */
    @Override
    public boolean test(@NotNull AbilityContext context) {
        var currentTick = context.currentTick();
        if (lastTriggerTick == NEVER_TRIGGERED) {
            lastTriggerTick = currentTick;
            return false;
        }
        var elapsedTicks = currentTick - lastTriggerTick;
        var intervalTicks = TickUtil.toTicks(intervalSupplier.get());
        if (elapsedTicks < intervalTicks) {
            return false;
        }
        lastTriggerTick = currentTick;
        return true;
    }

    public void reset() {
        lastTriggerTick = NEVER_TRIGGERED;
    }
}
