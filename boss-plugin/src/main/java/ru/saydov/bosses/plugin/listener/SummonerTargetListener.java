package ru.saydov.bosses.plugin.listener;

import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;

import org.bukkit.entity.Cat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Parrot;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.persistence.PersistentDataType;

import ru.saydov.bosses.core.boss.BossEntityIndex;
import ru.saydov.bosses.plugin.boss.SummonerBossDefinition;
import ru.saydov.bosses.plugin.boss.ability.SummonZombiesAbility;

/**
 * Ограничивает таргетинг Призывателя и миньонов до игроков и помощников
 * (волки / кошки / попугаи) — п. 2.1.5 ТЗ. Миньоны помечены PDC-тегом
 * {@link SummonZombiesAbility#MINION_TAG_KEY}; босс находится через {@link BossEntityIndex}.
 */
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class SummonerTargetListener implements Listener {

    private final BossEntityIndex bossIndex;

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onEntityTarget(EntityTargetEvent event) {
        if (!isSummonerOrMinion(event.getEntity())) {
            return;
        }

        var target = event.getTarget();
        if (target == null) {
            return;
        }

        if (!isAllowedTarget(target)) {
            event.setCancelled(true);
        }
    }

    private boolean isSummonerOrMinion(Entity entity) {
        if (isMinion(entity)) {
            return true;
        }

        var boss = bossIndex.findByEntity(entity);
        return boss != null && SummonerBossDefinition.ID.equals(boss.id());
    }

    private static boolean isMinion(Entity entity) {
        return entity.getPersistentDataContainer().has(SummonZombiesAbility.MINION_TAG_KEY, PersistentDataType.BYTE);
    }

    private static boolean isAllowedTarget(Entity target) {
        return target instanceof Player
                || target instanceof Wolf
                || target instanceof Cat
                || target instanceof Parrot;
    }
}
