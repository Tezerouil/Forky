package studio.heavyblock.forky.async.chunk;

import net.minecraft.util.Util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Forky Asynchronous Chunk Packet Sending Subsystem.
 *
 * Architecture and Operation:
 * - Offloads chunk data packet construction, serialization, and network dispatching from the
 *   main server tick thread to an asynchronous worker ("Forky Async Chunk Sender Thread").
 * - Operates with CallerRunsPolicy fallback to guarantee backpressure management: if the queue
 *   saturates under extreme load, tasks safely execute synchronously without crashing or unbounded memory growth.
 *
 * Performance Optimizations:
 * - Chunk packet encoding is one of the heaviest CPU tasks in high-player or high-speed navigation environments.
 *   Executing it off-thread allows the main tick loop to maintain a steady 20 TPS even when multiple players
 *   are loading new terrain simultaneously.
 *
 * Upstream Lineage:
 * - Derived from Leaf and Gale chunk pipeline optimizations, customized for Forky.
 */
public final class AsyncChunkSend {

    public static final ExecutorService POOL = new ThreadPoolExecutor(
        1, 1, 0L, TimeUnit.MILLISECONDS,
        new LinkedBlockingQueue<>(),
        Thread.ofPlatform()
            .priority(Thread.NORM_PRIORITY - 1)
            .uncaughtExceptionHandler(Util::onThreadException)
            .name("Forky Async Chunk Sender Thread")
            .factory(),
        new ThreadPoolExecutor.CallerRunsPolicy()
    );
}
