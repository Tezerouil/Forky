package studio.heavyblock.forky.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ModelAnimation {
    private final String key;
    private final String displayName;
    private final int durationTicks;
    private final int stepTicks;
    private final Map<Integer, List<String>> keyframes;
    private final Map<Integer, List<String>> soundKeyframes;

    public ModelAnimation(String key, String displayName, int durationTicks, int stepTicks,
                          Map<Integer, List<String>> keyframes,
                          Map<Integer, List<String>> soundKeyframes) {
        this.key = key;
        this.displayName = displayName != null && !displayName.isBlank() ? displayName : key;
        this.durationTicks = durationTicks > 0 ? durationTicks : 20;
        this.stepTicks = stepTicks > 0 ? stepTicks : 2;
        this.keyframes = keyframes != null ? keyframes : Collections.emptyMap();
        this.soundKeyframes = soundKeyframes != null ? soundKeyframes : Collections.emptyMap();
    }

    public String getKey() {
        return key;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getDurationTicks() {
        return durationTicks;
    }

    public int getStepTicks() {
        return stepTicks;
    }

    public Map<Integer, List<String>> getKeyframes() {
        return keyframes;
    }

    public Map<Integer, List<String>> getSoundKeyframes() {
        return soundKeyframes;
    }
}
