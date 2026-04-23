package ru.saydov.bosses.core.repository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import ru.saydov.bosses.api.exception.KillRepositoryException;
import ru.saydov.bosses.api.model.BossKill;
import ru.saydov.bosses.api.repository.BossKillRepository;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Декоратор над {@link BossKillRepository}, выносящий запись в отдельный поток.
 *
 * <p>JDBC-insert в SQLite — блокирующая операция на несколько миллисекунд; если вызывать
 * её из main thread Bukkit'а, это «подвисание» тика. Декоратор ставит сохранения в очередь
 * single-thread executor'а; основной поток освобождается мгновенно. Ошибки одной записи
 * логируются и не прерывают последующие.
 *
 * <p>{@link #initialize()} выполняется синхронно — первая запись не должна обгонять
 * открытие соединения. {@link #shutdown()} ждёт {@value #SHUTDOWN_TIMEOUT_SECONDS} секунд
 * на завершение незаписанных задач, затем прерывает и закрывает delegate.
 */
@Slf4j
@RequiredArgsConstructor
public final class AsyncBossKillRepository implements BossKillRepository {

    private static final long SHUTDOWN_TIMEOUT_SECONDS = 10L;
    private static final String WRITER_THREAD_NAME = "boss-kill-writer";

    private final BossKillRepository delegate;
    private ExecutorService executor;

    @Override
    public void initialize() {
        delegate.initialize();
        executor = Executors.newSingleThreadExecutor(runnable -> {
            var thread = new Thread(runnable, WRITER_THREAD_NAME);
            thread.setDaemon(true);
            return thread;
        });
    }

    @Override
    public void save(@NotNull BossKill kill) {
        if (executor == null || executor.isShutdown()) {
            throw new KillRepositoryException("Not initialized");
        }

        executor.submit(() -> {
            try {
                delegate.save(kill);
            } catch (RuntimeException e) {
                log.error("Failed to persist kill record for boss {}", kill.bossId().value(), e);
            }
        });
    }

    @Override
    public void shutdown() {
        if (executor != null) {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                    log.warn("Async writer did not drain within {}s, forcing shutdown", SHUTDOWN_TIMEOUT_SECONDS);
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                executor.shutdownNow();
            } finally {
                executor = null;
            }
        }
        delegate.shutdown();
    }
}
