package ru.saydov.bosses.core.command;

import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;

import ru.saydov.bosses.api.config.BossesConfig;
import ru.saydov.bosses.api.exception.ConfigReadException;
import ru.saydov.bosses.api.exception.LocalizationException;
import ru.saydov.bosses.api.locale.Localization;
import ru.saydov.bosses.api.locale.MessageKey;

import java.util.List;

/**
 * {@code /bosses reload} — горячая перезагрузка {@code config.yml} и {@code messages.yml} (п. 1.1.2 ТЗ).
 * Живые экземпляры не переспавниваются: display-name/HP/damage применятся при следующем респавне,
 * spawn-location и respawn-seconds подхватятся сразу через делегирующие геттеры реестра.
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class BossesReloadCommand implements CommandExecutor, TabCompleter {

    private static final String RELOAD_SUB = "reload";
    private static final String RELOAD_PERMISSION = "bosses.reload";

    private static final MessageKey SUCCESS_KEY = MessageKey.of("command.reload.success");
    private static final MessageKey FAILURE_KEY = MessageKey.of("command.reload.failure");
    private static final MessageKey NO_PERMISSION_KEY = MessageKey.of("command.reload.no-permission");
    private static final MessageKey UNKNOWN_KEY = MessageKey.of("command.reload.unknown");

    private final Localization localization;
    private final BossesConfig config;

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission(RELOAD_PERMISSION)) {
            sender.sendMessage(localization.message(NO_PERMISSION_KEY));
            return true;
        }

        if (args.length == 0 || !args[0].equalsIgnoreCase(RELOAD_SUB)) {
            sender.sendMessage(localization.message(UNKNOWN_KEY));
            return true;
        }

        try {
            localization.reload();
            config.reload();
        } catch (LocalizationException | ConfigReadException e) {
            log.warn("Reload failed", e);
            sender.sendMessage(localization.message(FAILURE_KEY, e.getMessage()));
            return true;
        }

        sender.sendMessage(localization.message(SUCCESS_KEY));
        return true;
    }

    @Override
    public @NotNull List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                               @NotNull String alias, @NotNull String[] args) {
        if (args.length != 1 || !sender.hasPermission(RELOAD_PERMISSION)) {
            return List.of();
        }
        if (RELOAD_SUB.startsWith(args[0].toLowerCase())) {
            return List.of(RELOAD_SUB);
        }
        return List.of();
    }
}
