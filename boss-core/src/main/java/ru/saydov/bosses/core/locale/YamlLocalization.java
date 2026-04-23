package ru.saydov.bosses.core.locale;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;

import ru.saydov.bosses.api.exception.LocalizationException;
import ru.saydov.bosses.api.locale.Localization;
import ru.saydov.bosses.api.locale.MessageKey;
import ru.saydov.bosses.api.util.MiniMessageFormat;

import java.io.File;
import java.util.List;

/**
 * YAML-реализация {@link Localization}. Снимок иммутабелен и подменяется через {@code volatile}.
 */
@Slf4j
@RequiredArgsConstructor
public final class YamlLocalization implements Localization {

    private final File file;
    private volatile YamlConfiguration snapshot;

    @Override
    public void reload() {
        if (!file.exists()) {
            throw new LocalizationException("Missing file: " + file.getAbsolutePath());
        }

        YamlConfiguration loaded;
        try {
            loaded = YamlConfiguration.loadConfiguration(file);
        } catch (RuntimeException e) {
            throw new LocalizationException("Parse failed: " + file.getAbsolutePath(), e);
        }

        snapshot = loaded;
        log.info("Localization reloaded from {}", file.getName());
    }

    @Override
    public @NotNull Component message(@NotNull MessageKey key, @NotNull Object... arguments) {
        var current = snapshot;
        if (current == null) {
            return missing(key);
        }

        var raw = current.getString(key.path());
        if (raw == null) {
            return missing(key);
        }

        return MiniMessageFormat.parse(raw, arguments);
    }

    @Override
    public @NotNull List<Component> lines(@NotNull MessageKey key, @NotNull Object... arguments) {
        var current = snapshot;
        if (current == null) {
            return List.of(missing(key));
        }

        var rawList = current.getStringList(key.path());
        if (!rawList.isEmpty()) {
            return rawList.stream()
                    .map(line -> MiniMessageFormat.parse(line, arguments))
                    .toList();
        }

        var single = current.getString(key.path());
        if (single == null) {
            return List.of(missing(key));
        }
        return List.of(MiniMessageFormat.parse(single, arguments));
    }

    private static Component missing(MessageKey key) {
        return Component.text("??" + key.path() + "??", NamedTextColor.RED);
    }
}
