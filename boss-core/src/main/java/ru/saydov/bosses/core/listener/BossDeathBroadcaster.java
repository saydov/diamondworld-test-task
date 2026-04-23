package ru.saydov.bosses.core.listener;

import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import ru.saydov.bosses.api.boss.value.PlayerDamage;
import ru.saydov.bosses.api.config.BossConfig;
import ru.saydov.bosses.api.config.BossesConfig;
import ru.saydov.bosses.api.event.BossDeathEvent;
import ru.saydov.bosses.api.locale.Localization;
import ru.saydov.bosses.api.locale.MessageKey;
import ru.saydov.bosses.api.util.MiniMessageFormat;

import java.util.Locale;

/**
 * Транслирует в глобальный чат имя босса и топ-3 по урону при {@link BossDeathEvent} (п. 1.6.3 ТЗ).
 */
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class BossDeathBroadcaster implements Listener {

    private static final MessageKey HEADER_KEY = MessageKey.of("boss.death.broadcast.header");
    private static final MessageKey ENTRY_KEY = MessageKey.of("boss.death.broadcast.entry");

    private final Localization localization;
    private final BossesConfig config;

    @EventHandler
    public void onBossDeath(BossDeathEvent event) {
        var displayName = config.boss(event.getBoss().id())
                .map(BossConfig::displayName)
                .map(MiniMessageFormat::parse)
                .orElse(Component.text(event.getBoss().id().value()));

        Bukkit.broadcast(localization.message(HEADER_KEY, displayName));

        var top = event.getTopDamagers();
        var rank = 1;
        for (var entry : top) {
            Bukkit.broadcast(formatEntry(rank, entry));
            rank++;
        }
    }

    private Component formatEntry(int rank, PlayerDamage entry) {
        return localization.message(ENTRY_KEY,
                rank,
                entry.playerName(),
                String.format(Locale.ROOT, "%.1f", entry.damage()));
    }
}
