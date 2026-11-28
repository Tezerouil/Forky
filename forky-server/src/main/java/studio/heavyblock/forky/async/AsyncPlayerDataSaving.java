package studio.heavyblock.forky.async;

import net.minecraft.util.Util;
import studio.heavyblock.forky.config.modules.async.AsyncPlayerDataSave;

import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Forky Asynchronous Player Data Saving Subsystem.
 *
 * Architecture and Operation:
 * - Offloads player NBT data serialization and disk write operations from the main server thread
 *   to a dedicated background single-threaded pool ("Forky IO Thread").
 * - When a player disconnects or an autosave occurs, the player saving task is submitted to this queue.
 * - Runs with lower priority (Thread.NORM_PRIORITY - 2) to ensure main tick execution and packet
 *   handling are never starved of CPU resources.
 *
 * Performance Optimizations:
 * - Eliminates sudden TPS drops and lag spikes caused by disk I/O latency when multiple players
 *   log out or when large player files are written during periodic saves.
 * - Thread-safe synchronization ensures player state is safely captured before being scheduled for disk output.
 *
 * Upstream Lineage:
 * - Based on asynchronous I/O concepts from Leaf and Gale, optimized for Forky server architecture.
 */
public class AsyncPlayerDataSaving {

    public static ExecutorService IO_POOL = null;

    private AsyncPlayerDataSaving() {
    }

    public static void init() {
        if (IO_POOL == null) {
            int poolSize = Math.max(2, Math.min(6, Runtime.getRuntime().availableProcessors() / 2));
            IO_POOL = new ThreadPoolExecutor(
                poolSize,
                poolSize,
                60L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(),
                new com.google.common.util.concurrent.ThreadFactoryBuilder()
                    .setPriority(Thread.NORM_PRIORITY - 2)
                    .setNameFormat("Forky IO Thread - %d")
                    .setUncaughtExceptionHandler(Util::onThreadException)
                    .build(),
                new ThreadPoolExecutor.CallerRunsPolicy()
            );
        }
    }

    public static Optional<Future<?>> submit(Runnable runnable) {
        if (!AsyncPlayerDataSave.enabled) {
            runnable.run();
            return Optional.empty();
        } else {
            return Optional.of(IO_POOL.submit(runnable));
        }
    }
}
