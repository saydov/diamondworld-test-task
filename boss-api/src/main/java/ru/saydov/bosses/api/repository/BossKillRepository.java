package ru.saydov.bosses.api.repository;

import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.model.BossKill;

/**
 * Хранилище записей убийств боссов (п. 1.1.3 ТЗ).
 */
public interface BossKillRepository {

    /** Идемпотентен. @throws ru.saydov.bosses.api.exception.KillRepositoryException при ошибке инициализации */
    void initialize();

    /** @throws ru.saydov.bosses.api.exception.KillRepositoryException при ошибке записи */
    void save(@NotNull BossKill kill);

    /** Безопасен для повторного вызова. */
    void shutdown();
}
