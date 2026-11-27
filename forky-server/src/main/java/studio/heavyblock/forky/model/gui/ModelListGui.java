package studio.heavyblock.forky.model.gui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import studio.heavyblock.forky.model.CustomModel;
import studio.heavyblock.forky.model.ModelManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModelListGui implements ForkyGuiHolder {
    private final Player player;
    private final Inventory inventory;
    private final Map<Integer, CustomModel> slotModelMap = new HashMap<>();

    public ModelListGui(Player player) {
        this.player = player;
        this.inventory = Bukkit.createInventory(this, 54, Component.text("Modèles BDEngine", NamedTextColor.DARK_GRAY));
        build();
    }

    private void build() {
        inventory.clear();
        slotModelMap.clear();

        ItemStack border = createItem(Material.GRAY_STAINED_GLASS_PANE, Component.text(" ", NamedTextColor.GRAY));
        for (int i = 0; i < 9; i++) {
            inventory.setItem(i, border);
            inventory.setItem(i + 45, border);
        }
        for (int i = 9; i < 45; i += 9) {
            inventory.setItem(i, border);
            inventory.setItem(i + 8, border);
        }

        int slot = 10;
        for (CustomModel model : ModelManager.getInstance().getModels()) {
            if (slot > 43) break;
            if (slot % 9 == 8) slot += 2;

            ItemStack item = new ItemStack(Material.STRUCTURE_BLOCK);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.displayName(Component.text(model.getName(), NamedTextColor.GOLD).decoration(TextDecoration.BOLD, true));
                List<Component> lore = new ArrayList<>();
                lore.add(Component.text("Version : ", NamedTextColor.GRAY).append(Component.text(model.getVersion(), NamedTextColor.WHITE)));
                lore.add(Component.text("Type : ", NamedTextColor.GRAY).append(Component.text(model.getType(), NamedTextColor.WHITE)));
                lore.add(Component.text("Parties visuelles : ", NamedTextColor.GRAY).append(Component.text(model.getPassengers().size(), NamedTextColor.YELLOW)));

                String animInfo = model.hasAnimations()
                    ? model.getAnimations().size() + " (" + String.join(", ", model.getAnimations().keySet()) + ")"
                    : "Aucune";
                lore.add(Component.text("Animations : ", NamedTextColor.GRAY).append(Component.text(animInfo, NamedTextColor.AQUA)));
                lore.add(Component.empty());
                lore.add(Component.text("▶ Clic gauche : Contrôler / Invoquer / Animer", NamedTextColor.GREEN));
                lore.add(Component.text("✖ Clic droit : Supprimer définitivement", NamedTextColor.RED));
                meta.lore(lore);
                item.setItemMeta(meta);
            }

            inventory.setItem(slot, item);
            slotModelMap.put(slot, model);
            slot++;
        }

        ItemStack info = createItem(Material.BOOK, Component.text("Comment importer un modèle ?", NamedTextColor.YELLOW).decoration(TextDecoration.BOLD, true));
        ItemMeta infoMeta = info.getItemMeta();
        if (infoMeta != null) {
            List<Component> lore = new ArrayList<>();
            lore.add(Component.text("1. Ouvrez https://bde.gg (BDEngine)", NamedTextColor.GRAY));
            lore.add(Component.text("2. Dans l'éditeur : File > Export to Minecraft Server", NamedTextColor.GRAY));
            lore.add(Component.text("3. Copiez le code d'export à 6 chiffres", NamedTextColor.GRAY));
            lore.add(Component.text("4. En jeu, tapez : ", NamedTextColor.GRAY).append(Component.text("/forky <id> <nom>", NamedTextColor.GOLD)));
            infoMeta.lore(lore);
            info.setItemMeta(infoMeta);
        }
        inventory.setItem(49, info);
    }

    public void open() {
        player.openInventory(inventory);
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    @Override
    public void onClick(Player player, int slot, int buttonNum, net.minecraft.world.inventory.ClickType clickType) {
        if (slotModelMap.containsKey(slot)) {
            CustomModel model = slotModelMap.get(slot);
            if (buttonNum == 1) { // Right click -> delete
                ModelManager.getInstance().deleteModel(model.getName());
                player.sendMessage(Component.text("Modèle '" + model.getName() + "' supprimé.", NamedTextColor.RED));
                build();
            } else { // Left click -> open control GUI
                new ModelControlGui(player, model).open();
            }
        }
    }

    private static ItemStack createItem(Material material, Component name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(name);
            item.setItemMeta(meta);
        }
        return item;
    }
}
