package ru.saydov.bosses.plugin.boss.ability;

import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Zombie;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.ability.Ability;
import ru.saydov.bosses.api.ability.AbilityContext;
import ru.saydov.bosses.api.ability.AbilityTrigger;
import ru.saydov.bosses.api.ability.trigger.CooldownAbilityTrigger;
import ru.saydov.bosses.api.locale.Localization;
import ru.saydov.bosses.api.locale.MessageKey;
import ru.saydov.bosses.api.util.PlayerLocator;
import ru.saydov.bosses.plugin.listener.SummonerTargetListener;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

/**
 * «Призыв» (п. 2.1.4.1) — 1–3 маленьких зомби на ближайшего игрока, раз в минуту.
 * В фазе бронирования ({@link ArmamentAbility#isActive}) кулдаун растягивается до 3 мин —
 * интервал отдаётся динамическим {@link CooldownAbilityTrigger} через supplier,
 * поэтому после возврата в обычную фазу отсчёт не «отпускается» мгновенно.
 */
@RequiredArgsConstructor
public final class SummonZombiesAbility implements Ability {

    /** Метка миньона для {@link SummonerTargetListener} (п. 2.1.5). */
    public static final NamespacedKey MINION_TAG_KEY = new NamespacedKey("diamondworld_bosses", "summoner_minion");

    private static final int MIN_SUMMONS = 1;
    private static final int MAX_SUMMONS = 3;
    private static final double SCAN_RANGE_BLOCKS = 32.0;
    private static final double SCATTER_RADIUS_BLOCKS = 2.0;
    private static final double BABY_SPAWN_HEIGHT_OFFSET = 0.5;
    private static final Duration NORMAL_COOLDOWN = Duration.ofMinutes(1);
    private static final Duration ARMAMENT_COOLDOWN = Duration.ofMinutes(3);
    private static final MessageKey MINION_NAME_KEY = MessageKey.of("summoner.minion.name");

    private final Localization localization;
    private final ArmamentAbility armamentAbility;
    private final PlayerLocator playerLocator;
    private final CooldownAbilityTrigger cooldown = new CooldownAbilityTrigger(this::currentInterval);

    @Override
    public @NotNull AbilityTrigger trigger() {
        return cooldown;
    }

    @Override
    public void execute(@NotNull AbilityContext context) {
        var bossEntity = context.boss().entity();
        if (bossEntity == null) {
            return;
        }

        var spawnLocation = bossEntity.getLocation();
        var world = spawnLocation.getWorld();
        if (world == null) {
            return;
        }

        var nearestPlayer = playerLocator.nearest(bossEntity, SCAN_RANGE_BLOCKS);
        var summonsCount = ThreadLocalRandom.current().nextInt(MIN_SUMMONS, MAX_SUMMONS + 1);

        for (var i = 0; i < summonsCount; i++) {
            var babyLocation = scatter(spawnLocation);
            var baby = world.spawn(babyLocation, Zombie.class, this::configureBabyZombie);
            if (nearestPlayer != null) {
                baby.setTarget(nearestPlayer);
            }
        }
    }

    @Override
    public void onSpawn(@NotNull AbilityContext context) {
        cooldown.reset();
    }

    private Duration currentInterval() {
        return armamentAbility.isActive() ? ARMAMENT_COOLDOWN : NORMAL_COOLDOWN;
    }

    private void configureBabyZombie(Zombie baby) {
        baby.setBaby();
        baby.customName(localization.message(MINION_NAME_KEY));
        baby.setCustomNameVisible(false);
        baby.setRemoveWhenFarAway(true);
        baby.setShouldBurnInDay(false);
        baby.getPersistentDataContainer().set(MINION_TAG_KEY, PersistentDataType.BYTE, (byte) 1);
    }

    private static Location scatter(Location origin) {
        var random = ThreadLocalRandom.current();
        return origin.clone().add(
                random.nextDouble(-SCATTER_RADIUS_BLOCKS, SCATTER_RADIUS_BLOCKS),
                BABY_SPAWN_HEIGHT_OFFSET,
                random.nextDouble(-SCATTER_RADIUS_BLOCKS, SCATTER_RADIUS_BLOCKS));
    }
}
