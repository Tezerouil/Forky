package org.dreeam.leaf.event;

public class BlockExplosionHitEvent extends studio.heavyblock.forky.event.BlockExplosionHitEvent {
    public BlockExplosionHitEvent(final org.bukkit.block.Block block, final org.bukkit.entity.Entity source, final org.bukkit.ExplosionResult result) {
        super(block, source, result);
    }
}
