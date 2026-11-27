package studio.heavyblock.forky.config.modules.async;

import studio.heavyblock.forky.config.ConfigModules;
import studio.heavyblock.forky.config.EnumConfigCategory;

public class AsyncPlayerDataSave extends ConfigModules {

    public String getBasePath() {
        return EnumConfigCategory.ASYNC.getBaseKeyName() + ".async-playerdata-save";
    }

    public static boolean enabled = true;

    @Override
    public void onLoaded() {
        config.addCommentRegionBased(getBasePath(), """
                Make PlayerData saving asynchronously.""",
            """
                异步保存玩家数据.""");

        enabled = config.getBoolean(getBasePath() + ".enabled", enabled);

        if (enabled) {
            studio.heavyblock.forky.async.AsyncPlayerDataSaving.init();
        }
    }
}
