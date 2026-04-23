package ru.saydov.bosses.core;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.multibindings.Multibinder;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import ru.saydov.bosses.api.config.BossesConfig;
import ru.saydov.bosses.api.hologram.Hologram;
import ru.saydov.bosses.api.locale.Localization;
import ru.saydov.bosses.api.registry.BossRegistry;
import ru.saydov.bosses.api.registry.ManagedBossRegistry;
import ru.saydov.bosses.api.repository.BossKillRepository;
import ru.saydov.bosses.api.util.PlayerLocator;
import ru.saydov.bosses.api.util.TickSource;
import ru.saydov.bosses.core.ability.AbilityExecutor;
import ru.saydov.bosses.core.boss.BossEntityIndex;
import ru.saydov.bosses.core.command.BossesReloadCommand;
import ru.saydov.bosses.core.config.YamlBossesConfig;
import ru.saydov.bosses.core.hologram.ArmorStandHologram;
import ru.saydov.bosses.core.listener.BossDamageListener;
import ru.saydov.bosses.core.listener.BossDeathBroadcaster;
import ru.saydov.bosses.core.listener.BossDeathListener;
import ru.saydov.bosses.core.locale.YamlLocalization;
import ru.saydov.bosses.core.registry.InMemoryBossRegistry;
import ru.saydov.bosses.core.repository.AsyncBossKillRepository;
import ru.saydov.bosses.core.repository.SqliteBossKillRepository;
import ru.saydov.bosses.core.task.BossLifecycleScheduler;
import ru.saydov.bosses.core.task.BossSpawner;
import ru.saydov.bosses.core.task.WaitingHologramManager;
import ru.saydov.bosses.core.util.BukkitPlayerLocator;

import java.io.File;
import java.util.function.Supplier;

/**
 * Базовые биндинги референс-имплементации API: конфиг/локализация поверх YAML,
 * SQLite-репозиторий с асинхронной записью, in-memory реестр, планировщик, спавнер,
 * менеджер голограмм, листенеры урона/смерти. Функциональный плагин подключает модуль
 * через {@code install(new BossesCoreModule(plugin))} и добавляет поверх свои
 * {@code BossDefinition} и специфичные листенеры через {@link Multibinder}.
 *
 * <p>Инициализирует {@link Multibinder}-ы для {@link ru.saydov.bosses.api.boss.BossDefinition}
 * и {@link Listener}, чтобы плагин мог делать {@code addBinding().to(...)} без дополнительной
 * настройки набора. Core-листенеры ({@link BossDamageListener}, {@link BossDeathListener},
 * {@link BossDeathBroadcaster}) регистрируются модулем автоматически.
 */
@RequiredArgsConstructor
public final class BossesCoreModule extends AbstractModule {

    private static final String CONFIG_FILE = "config.yml";
    private static final String MESSAGES_FILE = "messages.yml";

    private final Plugin plugin;

    @Override
    protected void configure() {
        bindBukkit();
        bindServices();
        bindCoreListeners();

        bind(BossesReloadCommand.class).in(Singleton.class);
    }

    private void bindBukkit() {
        bind(Plugin.class).toInstance(plugin);
        bind(PluginManager.class).toInstance(plugin.getServer().getPluginManager());
        bind(ProtocolManager.class).toInstance(ProtocolLibrary.getProtocolManager());
    }

    private void bindServices() {
        bind(InMemoryBossRegistry.class).in(Singleton.class);
        bind(BossRegistry.class).to(InMemoryBossRegistry.class);
        bind(ManagedBossRegistry.class).to(InMemoryBossRegistry.class);

        bind(BossEntityIndex.class).in(Singleton.class);
        bind(AbilityExecutor.class).in(Singleton.class);
        bind(BossSpawner.class).in(Singleton.class);
        bind(WaitingHologramManager.class).in(Singleton.class);
        bind(BossLifecycleScheduler.class).in(Singleton.class);
        bind(PlayerLocator.class).to(BukkitPlayerLocator.class).in(Singleton.class);
        bind(TickSource.class).toInstance(Bukkit::getCurrentTick);
    }

    private void bindCoreListeners() {
        var listeners = Multibinder.newSetBinder(binder(), Listener.class);
        listeners.addBinding().to(BossDamageListener.class).in(Singleton.class);
        listeners.addBinding().to(BossDeathListener.class).in(Singleton.class);
        listeners.addBinding().to(BossDeathBroadcaster.class).in(Singleton.class);
    }

    private File dataFile(String name) {
        return new File(plugin.getDataFolder(), name);
    }

    @Provides
    @Singleton
    private BossesConfig provideBossesConfig() {
        return new YamlBossesConfig(dataFile(CONFIG_FILE));
    }

    @Provides
    @Singleton
    private Localization provideLocalization() {
        return new YamlLocalization(dataFile(MESSAGES_FILE));
    }

    @Provides
    @Singleton
    private BossKillRepository provideBossKillRepository(BossesConfig config) {
        var sqlite = new SqliteBossKillRepository(dataFile(config.databaseFile()));
        return new AsyncBossKillRepository(sqlite);
    }

    /** Supplier, а не Provider<Hologram>: планировщик запрашивает новую голограмму на каждого ожидающего босса. */
    @Provides
    @Singleton
    private Supplier<Hologram> provideHologramFactory(ProtocolManager protocolManager) {
        return () -> new ArmorStandHologram(protocolManager);
    }
}
