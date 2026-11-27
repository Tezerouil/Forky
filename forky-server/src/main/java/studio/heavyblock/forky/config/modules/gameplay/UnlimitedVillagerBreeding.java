package studio.heavyblock.forky.config.modules.gameplay;

import studio.heavyblock.forky.config.ConfigModules;
import studio.heavyblock.forky.config.EnumConfigCategory;

public class UnlimitedVillagerBreeding extends ConfigModules {

    public String getBasePath() {
        return EnumConfigCategory.GAMEPLAY.getBaseKeyName() + ".unlimited-villager-breeding";
    }

    public static boolean enabled = true;

    @Override
    public void onLoaded() {
        config.addCommentRegionBased(getBasePath(), """
                Allows villagers to breed indefinitely without needing extra vacant beds.
                Removes the artificial bed limit on villager population per chunk.""",
            """
                允许村民无限繁殖，无需多余的空床。
                解除区块内村民数量的人口限制。""");
        enabled = config.getBoolean(getBasePath(), enabled);
    }
}
