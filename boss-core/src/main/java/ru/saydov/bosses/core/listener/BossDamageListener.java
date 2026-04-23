package ru.saydov.bosses.core.listener;

import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;

import net.kyori.adventure.text.Component;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.plugin.PluginManager;
import org.jetbrains.annotations.Nullable;

import ru.saydov.bosses.api.boss.Boss;
import ru.saydov.bosses.api.damage.DamageType;
import ru.saydov.bosses.api.event.BossDamageEvent;
import ru.saydov.bosses.api.locale.Localization;
import ru.saydov.bosses.api.locale.MessageKey;
import ru.saydov.bosses.core.ability.AbilityExecutor;
import ru.saydov.bosses.core.boss.BossEntityIndex;

import java.util.Locale;

/**
 * Обработчик урона по боссу в две фазы: NORMAL — отмена по {@code damageProtections},
 * MONITOR — запись в трекер, ActionBar, реактивный прогон умений с триггером по типу
 * урона (п. 1.4 ТЗ), публикация {@link BossDamageEvent}. MONITOR работает с уже
 * применённым уроном, поэтому HP и финальные значения актуальные.
 */
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class BossDamageListener implements Listener {

    private static final MessageKey ACTION_BAR_KEY = MessageKey.of("boss.damage.action-bar");

    private final BossEntityIndex bossIndex;
    private final PluginManager pluginManager;
    private final Localization localization;
    private final AbilityExecutor abilityExecutor;

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void cancelProtectedDamage(EntityDamageEvent event) {
        var boss = resolveBoss(event);
        if (boss == null) {
            return;
        }

        if (boss.definition().damageProtections().contains(DamageType.from(event.getCause()))) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamageApplied(EntityDamageEvent event) {
        var boss = resolveBoss(event);
        if (boss == null) {
            return;
        }

        var damageType = DamageType.from(event.getCause());
        var finalDamage = event.getFinalDamage();
        var attacker = resolveAttacker(event);
        if (attacker != null) {
            boss.combatTracker().registerDamage(attacker, finalDamage);
            sendActionBar(attacker, boss);
        }

        abilityExecutor.onDamage(boss, damageType);
        pluginManager.callEvent(new BossDamageEvent(boss, attacker, damageType, finalDamage));
    }

    private @Nullable Boss resolveBoss(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) {
            return null;
        }
        return bossIndex.findByEntity(entity);
    }

    private static Player resolveAttacker(EntityDamageEvent event) {
        if (!(event instanceof EntityDamageByEntityEvent byEntity)) {
            return null;
        }
        var damager = byEntity.getDamager();
        if (damager instanceof Player player) {
            return player;
        }
        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            return shooter;
        }
        return null;
    }

    private void sendActionBar(Player attacker, Boss boss) {
        var entity = boss.entity();
        if (entity == null) {
            return;
        }

        var maxHealthAttr = entity.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        var maxHealth = maxHealthAttr == null ? entity.getHealth() : maxHealthAttr.getValue();
        var remaining = Math.max(0.0, entity.getHealth());

        var customName = entity.customName();
        var displayName = customName != null ? customName : Component.text(boss.id().value());

        attacker.sendActionBar(localization.message(ACTION_BAR_KEY,
                displayName,
                String.format(Locale.ROOT, "%.1f", remaining),
                String.format(Locale.ROOT, "%.1f", maxHealth)));
    }
}
