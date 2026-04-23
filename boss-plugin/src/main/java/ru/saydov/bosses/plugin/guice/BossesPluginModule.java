package ru.saydov.bosses.plugin.guice;

import com.google.inject.AbstractModule;
import com.google.inject.Singleton;
import com.google.inject.multibindings.Multibinder;
import lombok.RequiredArgsConstructor;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import ru.saydov.bosses.api.boss.BossDefinition;
import ru.saydov.bosses.core.BossesCoreModule;
import ru.saydov.bosses.plugin.boss.RobberBossDefinition;
import ru.saydov.bosses.plugin.boss.SummonerBossDefinition;
import ru.saydov.bosses.plugin.listener.SummonerTargetListener;

/**
 * Модуль функционального плагина: подключает core-движок через {@link BossesCoreModule}
 * и добавляет продуктовую специфику — конкретные {@link BossDefinition} (Призыватель,
 * Разоритель) и листенеры, специфичные для одного из боссов ({@link SummonerTargetListener}).
 *
 * <p>Расширение списка боссов или добавление собственных листенеров — через
 * {@link Multibinder#addBinding()}; core автоматически подхватит их.
 */
@RequiredArgsConstructor
public final class BossesPluginModule extends AbstractModule {

    private final Plugin plugin;

    @Override
    protected void configure() {
        install(new BossesCoreModule(plugin));

        bindDefinitions();
        bindPluginListeners();
    }

    private void bindDefinitions() {
        var definitions = Multibinder.newSetBinder(binder(), BossDefinition.class);
        definitions.addBinding().to(SummonerBossDefinition.class).in(Singleton.class);
        definitions.addBinding().to(RobberBossDefinition.class).in(Singleton.class);
    }

    private void bindPluginListeners() {
        var listeners = Multibinder.newSetBinder(binder(), Listener.class);
        listeners.addBinding().to(SummonerTargetListener.class).in(Singleton.class);
    }
}
