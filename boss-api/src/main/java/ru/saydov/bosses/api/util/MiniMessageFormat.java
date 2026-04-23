package ru.saydov.bosses.api.util;

import lombok.experimental.UtilityClass;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;

/**
 * Парсер MiniMessage с позиционными плейсхолдерами {@code <0>}, {@code <1>}, …
 * Аргументы-{@link Component} сохраняют разметку, прочие — экранируются как plain-text
 * (защита от MiniMessage-инъекций через ники игроков).
 */
@UtilityClass
public class MiniMessageFormat {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    public @NotNull Component parse(@NotNull String template, @NotNull Object... arguments) {
        if (arguments.length == 0) {
            return MINI_MESSAGE.deserialize(template);
        }

        var resolvers = new TagResolver[arguments.length];
        for (var i = 0; i < arguments.length; i++) {
            var name = String.valueOf(i);
            var value = arguments[i];
            resolvers[i] = value instanceof Component component
                    ? Placeholder.component(name, component)
                    : Placeholder.unparsed(name, String.valueOf(value));
        }

        return MINI_MESSAGE.deserialize(template, resolvers);
    }
}
