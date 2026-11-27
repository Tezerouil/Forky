package studio.heavyblock.forky.config.modules.opt;

import studio.heavyblock.forky.config.ConfigModules;
import studio.heavyblock.forky.config.EnumConfigCategory;

public class ReduceUselessPackets extends ConfigModules {

    public String getBasePath() {
        return EnumConfigCategory.PERF.getBaseKeyName() + ".reduce-packets";
    }

    public static boolean reduceUselessEntityMovePackets = true;
    public static boolean filterClientboundSetEntityMotionPacket = true;
    public static boolean disableUselessParticles = false;

    @Override
    public void onLoaded() {
        reduceUselessEntityMovePackets = config.getBoolean(getBasePath() + ".reduce-entity-move-packets", reduceUselessEntityMovePackets);
        filterClientboundSetEntityMotionPacket = config.getBoolean(getBasePath() + ".reduce-entity-motion-packets", filterClientboundSetEntityMotionPacket);
        disableUselessParticles = config.getBoolean(getBasePath() + ".disable-useless-particles", disableUselessParticles);
    }
}
