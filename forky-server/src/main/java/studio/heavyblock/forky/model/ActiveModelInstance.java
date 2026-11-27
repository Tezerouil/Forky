package studio.heavyblock.forky.model;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class ActiveModelInstance {
    private final UUID rootEntityUuid;
    private final List<UUID> entityUuids;
    private final CustomModel model;
    private final ServerLevel serverLevel;
    private final String tag;

    private boolean looping = true;
    private ModelAnimation currentAnimation;
    private int currentTick = 0;
    private boolean isRunning = false;

    public ActiveModelInstance(UUID rootEntityUuid, List<UUID> entityUuids, CustomModel model, ServerLevel serverLevel, String tag) {
        this.rootEntityUuid = rootEntityUuid;
        this.entityUuids = entityUuids != null ? new ArrayList<>(entityUuids) : new ArrayList<>();
        this.model = model;
        this.serverLevel = serverLevel;
        this.tag = tag;
    }

    public UUID getRootEntityUuid() {
        return rootEntityUuid;
    }

    public List<UUID> getEntityUuids() {
        return Collections.unmodifiableList(entityUuids);
    }

    public CustomModel getModel() {
        return model;
    }

    public ServerLevel getServerLevel() {
        return serverLevel;
    }

    public String getTag() {
        return tag;
    }

    public boolean isLooping() {
        return looping;
    }

    public void setLooping(boolean looping) {
        this.looping = looping;
    }

    public void toggleLooping() {
        this.looping = !this.looping;
    }

    public ModelAnimation getCurrentAnimation() {
        return currentAnimation;
    }

    public boolean isRunning() {
        return isRunning;
    }

    public void startAnimation(ModelAnimation animation, boolean loop) {
        this.currentAnimation = animation;
        this.looping = loop;
        this.currentTick = 0;
        this.isRunning = true;
    }

    public void stopAnimation() {
        this.isRunning = false;
        this.currentAnimation = null;
        this.currentTick = 0;
    }

    public void tick() {
        if (!isRunning || currentAnimation == null) {
            return;
        }

        Entity root = serverLevel.getEntity(rootEntityUuid);
        if (root == null || root.isRemoved()) {
            stopAnimation();
            return;
        }

        int stepTicks = currentAnimation.getStepTicks();
        if (currentTick % stepTicks == 0) {
            int frame = currentTick / stepTicks;
            List<String> commands = currentAnimation.getKeyframes().get(frame);
            if (commands != null && !commands.isEmpty()) {
                CommandSourceStack source = serverLevel.getServer().createCommandSourceStack()
                    .withLevel(serverLevel)
                    .withPosition(root.position())
                    .withRotation(root.getRotationVector())
                    .withSuppressedOutput();

                for (String cmd : commands) {
                    serverLevel.getServer().getCommands().performPrefixedCommand(source, cmd);
                }
            }

            List<String> sounds = currentAnimation.getSoundKeyframes().get(frame);
            if (sounds != null && !sounds.isEmpty()) {
                CommandSourceStack source = serverLevel.getServer().createCommandSourceStack()
                    .withLevel(serverLevel)
                    .withPosition(root.position())
                    .withRotation(root.getRotationVector())
                    .withSuppressedOutput();

                for (String cmd : sounds) {
                    serverLevel.getServer().getCommands().performPrefixedCommand(source, cmd);
                }
            }
        }

        currentTick++;
        if (currentTick >= currentAnimation.getDurationTicks()) {
            if (looping) {
                currentTick = 0;
            } else {
                stopAnimation();
            }
        }
    }

    public void despawn() {
        stopAnimation();
        for (UUID uuid : entityUuids) {
            Entity e = serverLevel.getEntity(uuid);
            if (e != null) {
                e.discard();
            }
        }
        Entity root = serverLevel.getEntity(rootEntityUuid);
        if (root != null) {
            root.discard();
        }
    }
}
