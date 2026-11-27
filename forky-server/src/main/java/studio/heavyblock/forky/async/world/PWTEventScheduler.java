package studio.heavyblock.forky.async.world;

import com.google.common.util.concurrent.ThreadFactoryBuilder;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Forky Parallel World Ticking (PWT) Event Scheduler.
 *
 * Architecture and Operation:
 * - Provides an asynchronous event execution pipeline for multi-world operations.
 * - Under Parallel World Ticking, different Minecraft dimensions (Overworld, Nether, The End, and custom worlds)
 *   are ticked concurrently on separate dedicated worker threads.
 * - Cross-world interactions and asynchronous read/write operations schedule tasks through this scheduler
 *   to avoid thread contention and deadlocks between world tick workers.
 *
 * Performance Optimizations:
 * - Minecraft vanilla ticks all worlds sequentially on a single thread, restricting multi-core CPU utilization.
 * - Parallel World Ticking allows multi-core servers to scale performance linearly across multiple active worlds,
 *   greatly reducing overall tick time and MSPT (Milliseconds Per Tick).
 *
 * Upstream Lineage:
 * - Inspired by SparklyPaper and Folia concurrency models, adapted into Leaf and refined in Forky.
 */
public class PWTEventScheduler {

    private static volatile PWTEventScheduler instance;
    private final ExecutorService executor;

    private PWTEventScheduler() {
        this.executor = Executors.newCachedThreadPool(
            new ThreadFactoryBuilder()
                .setNameFormat("Forky PWT Event Scheduler Thread - %d")
                .setDaemon(true)
                .setPriority(Thread.NORM_PRIORITY - 2)
                .build()
        );
    }

    public static PWTEventScheduler getScheduler() {
        if (instance == null) {
            synchronized (PWTEventScheduler.class) {
                if (instance == null) {
                    instance = new PWTEventScheduler();
                }
            }
        }
        return instance;
    }

    public void scheduleTask(Runnable task) {
        this.executor.execute(task);
    }
}
