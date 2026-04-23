package ru.saydov.bosses.core.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.boss.BossId;
import ru.saydov.bosses.api.boss.value.BossLocation;
import ru.saydov.bosses.api.config.BossConfig;
import ru.saydov.bosses.api.config.BossesConfig;
import ru.saydov.bosses.api.exception.ConfigReadException;

import java.io.File;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * YAML-реализация {@link BossesConfig}. Снимок иммутабелен и подменяется атомарно
 * через {@code volatile}, так что чтение не блокируется во время reload.
 */
@Slf4j
@RequiredArgsConstructor
public final class YamlBossesConfig implements BossesConfig {

    private static final String DEFAULT_DATABASE_FILE = "bosses.db";

    private final File file;
    private volatile Snapshot snapshot = Snapshot.empty();

    @Override
    public void reload() {
        if (!file.exists()) {
            throw new ConfigReadException("Missing file: " + file.getAbsolutePath());
        }

        try {
            var yaml = YamlConfiguration.loadConfiguration(file);
            snapshot = Snapshot.parse(yaml);
            log.info("Config reloaded from {}", file.getName());
        } catch (RuntimeException e) {
            throw new ConfigReadException("Parse failed: " + file.getAbsolutePath(), e);
        }
    }

    @Override
    public @NotNull Optional<BossConfig> boss(@NotNull BossId id) {
        return Optional.ofNullable(snapshot.bosses().get(id));
    }

    @Override
    public @NotNull String databaseFile() {
        return snapshot.databaseFile();
    }

    private record Snapshot(Map<BossId, BossConfig> bosses, String databaseFile) {

        static Snapshot empty() {
            return new Snapshot(Map.of(), DEFAULT_DATABASE_FILE);
        }

        static Snapshot parse(YamlConfiguration yaml) {
            var bosses = new HashMap<BossId, BossConfig>();
            var section = yaml.getConfigurationSection("bosses");
            if (section != null) {
                for (var key : section.getKeys(false)) {
                    var bossSection = section.getConfigurationSection(key);
                    if (bossSection == null) {
                        continue;
                    }
                    var id = BossId.of(key);
                    bosses.put(id, parseBoss(id, bossSection));
                }
            }
            var dbFile = yaml.getString("database.file", DEFAULT_DATABASE_FILE);
            return new Snapshot(Map.copyOf(bosses), dbFile);
        }

        private static BossConfig parseBoss(BossId id, ConfigurationSection section) {
            var spawn = section.getConfigurationSection("spawn");
            if (spawn == null) {
                throw new ConfigReadException("Missing spawn: " + id.value());
            }

            var worldName = spawn.getString("world");
            if (worldName == null || worldName.isBlank()) {
                throw new ConfigReadException("Missing spawn.world: " + id.value());
            }
            var location = BossLocation.of(worldName,
                    spawn.getDouble("x"),
                    spawn.getDouble("y"),
                    spawn.getDouble("z"));

            var displayName = section.getString("display-name");
            if (displayName == null || displayName.isBlank()) {
                throw new ConfigReadException("Missing display-name: " + id.value());
            }

            if (!section.isSet("respawn-seconds")) {
                throw new ConfigReadException("Missing respawn-seconds: " + id.value());
            }
            var respawnSeconds = section.getLong("respawn-seconds");
            if (respawnSeconds <= 0) {
                throw new ConfigReadException("Invalid respawn-seconds: " + id.value());
            }

            if (!section.isSet("max-health")) {
                throw new ConfigReadException("Missing max-health: " + id.value());
            }
            var maxHealth = section.getDouble("max-health");
            if (maxHealth <= 0) {
                throw new ConfigReadException("Invalid max-health: " + id.value());
            }

            if (!section.isSet("base-damage")) {
                throw new ConfigReadException("Missing base-damage: " + id.value());
            }
            var baseDamage = section.getDouble("base-damage");
            if (baseDamage < 0) {
                throw new ConfigReadException("Invalid base-damage: " + id.value());
            }

            return BossConfig.builder()
                    .id(id)
                    .displayName(displayName)
                    .spawnLocation(location)
                    .respawnTime(Duration.ofSeconds(respawnSeconds))
                    .maxHealth(maxHealth)
                    .baseDamage(baseDamage)
                    .build();
        }
    }
}
