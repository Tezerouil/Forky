package org.dreeam.leaf.util;

public final class LeafConstants {

    private LeafConstants() {
    }

    public static final boolean DISABLE_VANILLA_PROFILER = Boolean.getBoolean("Forky.disable-vanilla-profiler") || Boolean.getBoolean("Leaf.disable-vanilla-profiler");
    public static final boolean ENABLE_FMA = Boolean.getBoolean("Forky.enableFMA") || Boolean.getBoolean("Leaf.enableFMA");
    public static final boolean ENABLE_IO_URING = Boolean.getBoolean("Forky.enable-io-uring") || Boolean.getBoolean("Leaf.enable-io-uring");
    public static final boolean ENABLE_BASE64CODER_WARNING = Boolean.getBoolean("Forky.enable-base64coder-warning") || Boolean.getBoolean("Leaf.enable-base64coder-warning");
    public static final boolean DISABLE_VANILLA_DEBUG_FEATURE = Boolean.getBoolean("Forky.disable-vanilla-debug-feature") || Boolean.getBoolean("Leaf.disable-vanilla-debug-feature");
    public static final String LINEAR_V2_READ_ONLY_FLAG = "Forky.linear-v2-read-only";
    public static final boolean LINEAR_V2_READ_ONLY = Boolean.getBoolean(LINEAR_V2_READ_ONLY_FLAG) || Boolean.getBoolean("Leaf.linear-v2-read-only");

    public static final String DISABLE_VANILLA_PROFILER_DOCS_URL = "https://discord.gg/cZ92tUYyFp";
}
