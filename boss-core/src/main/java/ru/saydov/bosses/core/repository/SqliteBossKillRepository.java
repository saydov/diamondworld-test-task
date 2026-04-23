package ru.saydov.bosses.core.repository;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

import ru.saydov.bosses.api.boss.value.PlayerDamage;
import ru.saydov.bosses.api.exception.KillRepositoryException;
import ru.saydov.bosses.api.model.BossKill;
import ru.saydov.bosses.api.repository.BossKillRepository;

/**
 * SQLite-хранилище убийств. Одно соединение на жизнь плагина, все методы {@code synchronized}.
 * {@code top_damagers} сериализуется как {@code [{"player": "Ник", "damage": "12.5"}, ...]} (п. 1.1.3 ТЗ).
 */
@Slf4j
@RequiredArgsConstructor
public final class SqliteBossKillRepository implements BossKillRepository {

    private static final String CREATE_TABLE_SQL = """
            CREATE TABLE IF NOT EXISTS boss_kills (
                id            INTEGER PRIMARY KEY AUTOINCREMENT,
                boss_id       TEXT     NOT NULL,
                killed_at     INTEGER  NOT NULL,
                top_damagers  TEXT     NOT NULL
            )
            """;

    private static final String INSERT_SQL = """
            INSERT INTO boss_kills (boss_id, killed_at, top_damagers)
            VALUES (?, ?, ?)
            """;

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    private final File databaseFile;
    private Connection connection;

    private static String serializeTop(List<PlayerDamage> top) {
        var array = new JsonArray();
        for (var entry : top) {
            var obj = new JsonObject();
            obj.addProperty("player", entry.playerName());
            obj.addProperty("damage", String.valueOf(entry.damage()));
            array.add(obj);
        }
        return GSON.toJson(array);
    }

    private void ensureParentDirExists() {
        var parent = databaseFile.getParentFile();
        if (parent == null || parent.exists()) {
            return;
        }
        if (!parent.mkdirs()) {
            throw new KillRepositoryException("Create dir failed: " + parent.getAbsolutePath());
        }
    }

    private void openConnectionAndCreateSchema() throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite:" + databaseFile.getAbsolutePath());
        try (var statement = connection.createStatement()) {
            statement.executeUpdate(CREATE_TABLE_SQL);
        }
    }

    private void ensureConnected() {
        if (connection == null) {
            throw new KillRepositoryException("Not initialized: " + databaseFile.getAbsolutePath());
        }
    }

    @Override
    public synchronized void initialize() {
        if (connection != null) {
            return;
        }

        ensureParentDirExists();

        try {
            openConnectionAndCreateSchema();
            log.info("SQLite repository initialized at {}", databaseFile.getName());
        } catch (SQLException e) {
            throw new KillRepositoryException("Initialize failed: " + databaseFile.getAbsolutePath(), e);
        }
    }

    @Override
    public synchronized void save(@NotNull BossKill kill) {
        ensureConnected();

        try (var ps = connection.prepareStatement(INSERT_SQL)) {
            ps.setString(1, kill.bossId().value());
            ps.setLong(2, kill.killedAt().toEpochMilli());
            ps.setString(3, serializeTop(kill.topDamagers()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KillRepositoryException("Save failed: " + kill.bossId().value(), e);
        }
    }

    @Override
    public synchronized void shutdown() {
        if (connection == null) {
            return;
        }

        try {
            connection.close();
            log.info("SQLite repository closed");
        } catch (SQLException e) {
            log.warn("Failed to close SQLite connection", e);
        } finally {
            connection = null;
        }
    }
}
