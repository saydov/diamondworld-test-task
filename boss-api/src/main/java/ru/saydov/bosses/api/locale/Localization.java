package ru.saydov.bosses.api.locale;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Локализация MiniMessage-шаблонов. Поддерживает горячий reload через {@link #reload()}.
 *
 * <p>Плейсхолдеры — позиционные теги {@code <0>}, {@code <1>}, … Аргументы-{@link Component}
 * сохраняют разметку, прочие подставляются как plain-text (экранируются от MiniMessage-инъекций).
 * При отсутствии ключа возвращается красная заглушка {@code ??path??}.
 */
public interface Localization {

    /** @throws ru.saydov.bosses.api.exception.LocalizationException если файл недоступен или повреждён. */
    void reload();

    @NotNull Component message(@NotNull MessageKey key, @NotNull Object... arguments);

    /** Если узел — строка, оборачивается в одноэлементный список; если список — парсится построчно. */
    @NotNull List<Component> lines(@NotNull MessageKey key, @NotNull Object... arguments);
}
