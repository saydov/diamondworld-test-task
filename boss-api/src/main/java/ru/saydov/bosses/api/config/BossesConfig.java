package ru.saydov.bosses.api.config;

import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.boss.BossId;

import java.util.Optional;

/**
 * Корневая конфигурация модуля — список {@link BossConfig} по id + общие настройки (путь к БД).
 */
public interface BossesConfig {

    /**
     * Перечитывает конфигурацию с диска; сохраняет предыдущий снимок при ошибке парсинга.
     *
     * @throws ru.saydov.bosses.api.exception.ConfigReadException если файл недоступен или невалиден
     */
    void reload();

    @NotNull Optional<BossConfig> boss(@NotNull BossId id);

    /** Относительный путь к файлу SQLite — по умолчанию {@code bosses.db}. */
    @NotNull String databaseFile();
}
