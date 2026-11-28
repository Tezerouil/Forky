package studio.heavyblock.forky.rust;

import java.util.logging.Level;
import java.util.logging.Logger;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.zip.CRC32;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Forky Native Rust Acceleration Bridge.
 *
 * Provides ultra-fast, off-heap native routines for:
 * 1. High-throughput player data compression / decompression (Fast GZIP).
 * 2. Vectorized SIMD distance filtering for large-scale player entity tracking.
 * 3. Hardware-accelerated CRC32 checksums.
 *
 * If the native library is unavailable or fails to load, it safely and transparently
 * falls back to 100% compliant pure Java routines, guaranteeing zero data loss
 * and complete stability.
 */
public final class ForkyNative {

    private static final Logger LOGGER = Logger.getLogger("Forky-Native");
    private static volatile boolean available = false;
    private static String nativeVersion = "None";

    static {
        loadNative();
    }

    private ForkyNative() {
    }

    private static void loadNative() {
        try {
            String osName = System.getProperty("os.name", "").toLowerCase();
            String libResourcePath;
            String libFileName;

            if (osName.contains("win")) {
                libResourcePath = "/natives/windows/forky_native.dll";
                libFileName = "forky_native.dll";
            } else if (osName.contains("linux")) {
                libResourcePath = "/natives/linux/libforky_native.so";
                libFileName = "libforky_native.so";
            } else {
                LOGGER.info("[Forky-Native] Native acceleration is currently optimized for Windows and Linux. Falling back to Java routines.");
                return;
            }

            InputStream in = ForkyNative.class.getResourceAsStream(libResourcePath);
            if (in == null) {
                LOGGER.log(Level.INFO, () -> "[Forky-Native] Embedded native library not bundled for this platform (" + libResourcePath + "), using Java routines.");
                return;
            }

            File tempDir = new File(System.getProperty("java.io.tmpdir"), "forky_natives");
            tempDir.mkdirs();
            File tempLib = new File(tempDir, System.currentTimeMillis() + "_" + libFileName);
            tempLib.deleteOnExit();

            try (FileOutputStream out = new FileOutputStream(tempLib)) {
                in.transferTo(out);
            }

            System.load(tempLib.getAbsolutePath());
            if (isAvailable()) {
                available = true;
                nativeVersion = getVersion();
                LOGGER.info("[Forky-Native] Rust acceleration active: " + nativeVersion);
            }
        } catch (Throwable t) {
            LOGGER.log(Level.INFO, () -> "[Forky-Native] Native acceleration bridge could not be initialized (" + t.getMessage() + "). Operating with pure Java fallback.");
            available = false;
        }
    }

    public static boolean isNativeActive() {
        return available;
    }

    public static String getNativeVersion() {
        return nativeVersion;
    }

    // Native JNI Declarations
    private static native boolean isAvailable();
    private static native String getVersion();
    private static native byte[] compressPlayerData(byte[] input, int level);
    private static native byte[] decompressPlayerData(byte[] input);
    private static native int filterVisibleEntities(double[] entityCoords, int count, double playerX, double playerY, double playerZ, double maxDistSq, int[] outIndices);
    private static native long fastCrc32(byte[] data, int offset, int length);

    /**
     * Compress raw byte data to GZIP format.
     */
    public static byte[] compress(byte[] data, int level) {
        if (data == null || data.length == 0) {
            return new byte[0];
        }
        if (available) {
            try {
                byte[] res = compressPlayerData(data, level);
                if (res != null) {
                    return res;
                }
            } catch (Throwable ignored) {
            }
        }

        // Pure Java Fallback
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream(data.length / 2);
            try (GZIPOutputStream gzos = new GZIPOutputStream(baos)) {
                gzos.write(data);
            }
            return baos.toByteArray();
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "[Forky-Native] Error in Java compression fallback", e);
            return data;
        }
    }

    /**
     * Decompress GZIP byte data to raw bytes.
     */
    public static byte[] decompress(byte[] compressed) {
        if (compressed == null || compressed.length == 0) {
            return new byte[0];
        }
        if (available) {
            try {
                byte[] res = decompressPlayerData(compressed);
                if (res != null) {
                    return res;
                }
            } catch (Throwable ignored) {
            }
        }

        // Pure Java Fallback
        try {
            ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
            try (GZIPInputStream gzis = new GZIPInputStream(bais);
                 ByteArrayOutputStream baos = new ByteArrayOutputStream(compressed.length * 2)) {
                gzis.transferTo(baos);
                return baos.toByteArray();
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "[Forky-Native] Error in Java decompression fallback", e);
            return compressed;
        }
    }

    /**
     * SIMD filter for visible entities around a player.
     */
    public static int filterVisible(double[] coords, int count, double px, double py, double pz, double maxDistSq, int[] outIndices) {
        if (count <= 0) return 0;
        if (available) {
            try {
                int res = filterVisibleEntities(coords, count, px, py, pz, maxDistSq, outIndices);
                if (res >= 0) return res;
            } catch (Throwable ignored) {
            }
        }

        // Pure Java Fallback
        int matched = 0;
        for (int i = 0; i < count; i++) {
            int base = i * 3;
            double dx = coords[base] - px;
            double dy = coords[base + 1] - py;
            double dz = coords[base + 2] - pz;
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq <= maxDistSq) {
                outIndices[matched++] = i;
            }
        }
        return matched;
    }

    /**
     * Fast CRC32 calculation.
     */
    public static long crc32(byte[] data, int offset, int length) {
        if (data == null || length <= 0) return 0L;
        if (available) {
            try {
                return fastCrc32(data, offset, length);
            } catch (Throwable ignored) {
            }
        }

        CRC32 crc = new CRC32();
        crc.update(data, offset, length);
        return crc.getValue();
    }
}
