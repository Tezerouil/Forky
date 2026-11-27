package studio.heavyblock.forky.config.modules.network;

import studio.heavyblock.forky.config.ConfigModules;
import studio.heavyblock.forky.config.EnumConfigCategory;

public class AlternativeJoin extends ConfigModules {

    public String getBasePath() {
        return EnumConfigCategory.NETWORK.getBaseKeyName();
    }

    public static boolean enabled = false;

    @Override
    public void onLoaded() {
        enabled = config.getBoolean(getBasePath() + ".async-switch-state", enabled, config.pickStringRegionBased(
            "Async switch connection state.",
            "异步切换连接状态."));
    }
}
