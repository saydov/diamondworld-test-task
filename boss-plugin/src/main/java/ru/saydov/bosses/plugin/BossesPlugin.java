package ru.saydov.bosses.plugin;

import com.google.inject.Guice;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import ru.saydov.bosses.api.boss.BossDefinition;
import ru.saydov.bosses.api.config.BossesConfig;
import ru.saydov.bosses.api.locale.Localization;
import ru.saydov.bosses.api.registry.BossRegistry;
import ru.saydov.bosses.api.repository.BossKillRepository;
import ru.saydov.bosses.core.command.BossesReloadCommand;
import ru.saydov.bosses.plugin.guice.BossesPluginModule;
import ru.saydov.bosses.core.task.BossLifecycleScheduler;

import java.util.Objects;
import java.util.Set;

/**
 * Точка входа Bukkit-плагина: поднимает Guice, регистрирует шаблоны, слушателей и команду.
 * Field injection — потому что Bukkit инстанцирует {@link JavaPlugin} no-arg конструктором.
 */
@Slf4j
public final class BossesPlugin extends JavaPlugin {

    private static final String RELOAD_COMMAND = "bosses";

    @Inject
    private BossLifecycleScheduler lifecycleScheduler;

    @Inject
    private BossesConfig config;

    @Inject
    private Localization localization;

    @Inject
    private BossKillRepository killRepository;

    @Inject
    private BossRegistry registry;

    @Inject
    private Set<BossDefinition> definitions;

    @Inject
    private Set<Listener> listeners;

    @Inject
    private BossesReloadCommand reloadCommand;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("messages.yml", false);

        var injector = Guice.createInjector(new BossesPluginModule(this));
        injector.injectMembers(this);

        config.reload();
        localization.reload();
        killRepository.initialize();

        definitions.forEach(registry::register);
        listeners.forEach(listener -> getServer().getPluginManager().registerEvents(listener, this));

        registerCommands();
        lifecycleScheduler.start();

        log.info("Bosses plugin enabled with {} definitions", definitions.size());
    }

    @Override
    public void onDisable() {
        if (lifecycleScheduler != null) {
            lifecycleScheduler.stop();
        }

        if (killRepository != null) {
            killRepository.shutdown();
        }

        log.info("Bosses plugin disabled");
    }

    private void registerCommands() {
        var command = Objects.requireNonNull(getCommand(RELOAD_COMMAND),
                "Missing command in plugin.yml: " + RELOAD_COMMAND);
        command.setExecutor(reloadCommand);
        command.setTabCompleter(reloadCommand);
    }
}
