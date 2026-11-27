package studio.heavyblock.forky.model.gui;

import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryHolder;

public interface ForkyGuiHolder extends InventoryHolder {
    void onClick(Player player, int slot, int buttonNum, net.minecraft.world.inventory.ClickType clickType);
}
