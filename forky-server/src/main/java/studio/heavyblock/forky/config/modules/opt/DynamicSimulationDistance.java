package studio.heavyblock.forky.config.modules.opt;

import studio.heavyblock.forky.config.ConfigModules;
import studio.heavyblock.forky.config.EnumConfigCategory;
import studio.heavyblock.forky.config.ForkyConfig;

public class DynamicSimulationDistance extends ConfigModules {

    public static boolean enabled = true;
    public static int minSimulationDistance = 3;
    public static int maxSimulationDistance = 8;
    public static double throttleMsptThreshold = 45.0;
    public static double recoveryMsptThreshold = 30.0;

    @Override
    public void onLoaded() {
        enabled = config.getBoolean(EnumConfigCategory.PERF.getBaseKeyName() + ".dynamic-simulation-distance.enabled", true,
                "Dynamically adjust simulation distance based on MSPT to maintain 20 TPS.");
        minSimulationDistance = config.getInt(EnumConfigCategory.PERF.getBaseKeyName() + ".dynamic-simulation-distance.min-distance", 3,
                "The minimum simulation distance to drop to during heavy load.");
        maxSimulationDistance = config.getInt(EnumConfigCategory.PERF.getBaseKeyName() + ".dynamic-simulation-distance.max-distance", 8,
                "The maximum simulation distance to use when the server is performing well.");
        throttleMsptThreshold = config.getDouble(EnumConfigCategory.PERF.getBaseKeyName() + ".dynamic-simulation-distance.throttle-mspt-threshold", 45.0,
                "If MSPT goes above this value, the simulation distance will be reduced.");
        recoveryMsptThreshold = config.getDouble(EnumConfigCategory.PERF.getBaseKeyName() + ".dynamic-simulation-distance.recovery-mspt-threshold", 30.0,
                "If MSPT stays below this value, the simulation distance will be increased.");
    }
}
