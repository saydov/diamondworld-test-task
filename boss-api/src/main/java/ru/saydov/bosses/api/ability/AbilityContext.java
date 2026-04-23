package ru.saydov.bosses.api.ability;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.saydov.bosses.api.boss.Boss;
import ru.saydov.bosses.api.damage.DamageType;

/**
 * Иммутабельный контекст одного вызова триггера или тела умения. Создаётся только
 * через {@link #of}; {@code lastDamageType} заполняется реактивными вызовами из
 * damage-листенера, {@code null} на обычном тике и хуках жизненного цикла.
 */
@Getter
@ToString
@Accessors(fluent = true)
@RequiredArgsConstructor(staticName = "of")
public final class AbilityContext {

    @NotNull
    private final Boss boss;

    @Nullable
    private final DamageType lastDamageType;

    private final long currentTick;

    /** Фабрика для обычного тика планировщика, когда urona ещё не было. */
    public static @NotNull AbilityContext tick(@NotNull Boss boss, long currentTick) {
        return new AbilityContext(boss, null, currentTick);
    }
}
