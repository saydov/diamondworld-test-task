package ru.saydov.bosses.core.task;

import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.boss.BossStatus;
import ru.saydov.bosses.api.boss.ManagedBoss;
import ru.saydov.bosses.api.config.BossConfig;
import ru.saydov.bosses.api.config.BossesConfig;
import ru.saydov.bosses.api.hologram.Hologram;
import ru.saydov.bosses.api.hologram.HologramLine;
import ru.saydov.bosses.api.locale.Localization;
import ru.saydov.bosses.api.locale.MessageKey;
import ru.saydov.bosses.api.util.DurationFormat;
import ru.saydov.bosses.api.util.MiniMessageFormat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Жизненный цикл голограмм для боссов в статусе {@link BossStatus#WAITING}.
 *
 * <p>На каждого ожидающего босса создаётся одна голограмма с приветствием и
 * таймером до спавна. При переходе босса в {@link BossStatus#ALIVE} или смерти
 * плагина — голограммы снимаются.
 */
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class WaitingHologramManager {

    private static final MessageKey GREETING_KEY = MessageKey.of("hologram.waiting.greeting");
    private static final MessageKey COUNTDOWN_KEY = MessageKey.of("hologram.waiting.countdown");

    private final BossesConfig config;
    private final Localization localization;
    private final Supplier<Hologram> hologramFactory;

    private final Map<ManagedBoss, Hologram> waitingHolograms = new HashMap<>();

    /** Безопасно устанавливает голограмму для боссов в ожидании; для ALIVE — no-op. */
    public void installIfWaiting(@NotNull ManagedBoss boss) {
        if (boss.status() != BossStatus.WAITING) {
            return;
        }
        waitingHolograms.computeIfAbsent(boss, this::createHologram);
    }

    /** Обновляет текст голограммы; если ещё не создана — создаёт. */
    public void tick(@NotNull ManagedBoss boss) {
        var hologram = waitingHolograms.computeIfAbsent(boss, this::createHologram);
        hologram.tick();
    }

    /** Снимает одну голограмму — вызывается при переходе босса в ALIVE. */
    public void remove(@NotNull ManagedBoss boss) {
        var hologram = waitingHolograms.remove(boss);
        if (hologram != null) {
            hologram.remove();
        }
    }

    /** Снимает все голограммы — для shutdown/reload. */
    public void removeAll() {
        waitingHolograms.values().forEach(Hologram::remove);
        waitingHolograms.clear();
    }

    private Hologram createHologram(ManagedBoss boss) {
        var hologram = hologramFactory.get();
        var displayName = config.boss(boss.id())
                .map(BossConfig::displayName)
                .map(MiniMessageFormat::parse)
                .orElse(Component.text(boss.id().value()));

        List<HologramLine> lines = List.of(
                viewer -> localization.message(GREETING_KEY, viewer.getName()),
                viewer -> localization.message(COUNTDOWN_KEY,
                        displayName,
                        DurationFormat.humanReadable(boss.timeUntilSpawn(), localization)));
        hologram.setLines(lines);

        var location = boss.spawnLocation().toBukkit();
        if (location != null) {
            hologram.spawn(location.add(0, 2, 0));
        }
        return hologram;
    }
}
