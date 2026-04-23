package ru.saydov.bosses.core.hologram;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import ru.saydov.bosses.api.hologram.Hologram;
import ru.saydov.bosses.api.hologram.HologramLine;

/**
 * Голограмма на невидимых ArmorStand'ах с персонализацией через ENTITY_METADATA-пакеты.
 *
 * <p>Серверный стенд один для всех игроков, но {@link HologramLine#renderFor(Player)} даёт
 * per-player текст, который рассылается через ProtocolLib. Рендер троттлится до
 * {@value #REFRESH_INTERVAL_TICKS} тиков; за пределами {@value #VIEW_RANGE_BLOCKS} блоков
 * игроки не получают обновлений.
 *
 * <p>JSON-сериализация {@link Component} кешируется в рамках одного кадра — типично
 * строки вроде «таймера респавна» одинаковы для всех зрителей, достаточно одной
 * сериализации и N рассылок.
 */
@Slf4j
@RequiredArgsConstructor
public final class ArmorStandHologram implements Hologram {

    private static final double LINE_SPACING_BLOCKS = 0.3;
    private static final int VIEW_RANGE_BLOCKS = 64;
    private static final double VIEW_RANGE_SQUARED = (double) VIEW_RANGE_BLOCKS * VIEW_RANGE_BLOCKS;
    private static final int REFRESH_INTERVAL_TICKS = 20;
    private static final int CUSTOM_NAME_METADATA_INDEX = 2;

    private final ProtocolManager protocolManager;

    private final List<ArmorStand> stands = new ArrayList<>();
    private List<HologramLine> lines = List.of();
    private Location anchor;
    private int tickCounter;

    private static Object serializeHandle(Component text) {
        var json = GsonComponentSerializer.gson().serialize(text);
        return WrappedChatComponent.fromJson(json).getHandle();
    }

    private void configureStand(ArmorStand stand) {
        stand.setVisible(false);
        stand.setSmall(true);
        stand.setMarker(true);
        stand.setGravity(false);
        stand.setInvulnerable(true);
        stand.setCustomNameVisible(true);
        stand.customName(Component.text(" "));
    }

    private void sendPersonalName(Player viewer, ArmorStand stand, Component text,
                                  Map<Component, Object> frameCache) {
        var nameHandle = frameCache.computeIfAbsent(text, ArmorStandHologram::serializeHandle);

        var packet = protocolManager.createPacket(PacketType.Play.Server.ENTITY_METADATA);
        packet.getIntegers().write(0, stand.getEntityId());

        var serializer = WrappedDataWatcher.Registry.getChatComponentSerializer(true);
        var dataValue = new WrappedDataValue(CUSTOM_NAME_METADATA_INDEX, serializer, Optional.of(nameHandle));
        packet.getDataValueCollectionModifier().write(0, List.of(dataValue));

        try {
            protocolManager.sendServerPacket(viewer, packet);
        } catch (RuntimeException e) {
            log.error("Failed to send hologram metadata to {}", viewer.getName(), e);
        }
    }

    @Override
    public void spawn(@NotNull Location location) {
        remove();
        var world = location.getWorld();
        if (world == null) {
            log.warn("Cannot spawn hologram - world is not loaded");
            return;
        }

        anchor = location.clone();
        tickCounter = 0;
        var cursor = location.clone().add(0, lines.size() * LINE_SPACING_BLOCKS, 0);
        for (var i = 0; i < lines.size(); i++) {
            var stand = world.spawn(cursor, ArmorStand.class, this::configureStand);
            stands.add(stand);
            cursor = cursor.subtract(0, LINE_SPACING_BLOCKS, 0);
        }
    }

    @Override
    public void remove() {
        stands.forEach(Entity::remove);
        stands.clear();
        anchor = null;
    }

    @Override
    public void setLines(@NotNull List<HologramLine> lines) {
        this.lines = List.copyOf(lines);
        var needsRespawn = !stands.isEmpty() && anchor != null && stands.size() != this.lines.size();
        if (needsRespawn) {
            spawn(anchor);
        }
    }

    @Override
    public void tick() {
        if (++tickCounter % REFRESH_INTERVAL_TICKS != 0) {
            return;
        }

        if (stands.isEmpty() || anchor == null) {
            return;
        }

        var world = anchor.getWorld();
        if (world == null) {
            return;
        }

        var frameCache = new HashMap<Component, Object>();
        for (var viewer : world.getPlayers()) {
            if (viewer.getLocation().distanceSquared(anchor) > VIEW_RANGE_SQUARED) {
                continue;
            }

            for (var i = 0; i < stands.size(); i++) {
                sendPersonalName(viewer, stands.get(i), lines.get(i).renderFor(viewer), frameCache);
            }
        }
    }
}
