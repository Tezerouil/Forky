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
import studio.heavyblock.forky.model.ActiveModelInstance;
import studio.heavyblock.forky.model.CustomModel;
import studio.heavyblock.forky.model.ModelAnimation;
import studio.heavyblock.forky.model.ModelManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModelControlGui implements ForkyGuiHolder {
    private final Player player;
    private final CustomModel model;
    private final Inventory inventory;
    private final Map<Integer, ModelAnimation> slotAnimMap = new HashMap<>();

    private static final int SLOT_SPAWN = 11;
    private static final int SLOT_DESPAWN = 13;
    private static final int SLOT_LOOP = 15;
    private static final int SLOT_BACK = 45;
    private static final int SLOT_DELETE = 53;

    public ModelControlGui(Player player, CustomModel model) {
        this.player = player;
        this.model = model;
        this.inventory = Bukkit.createInventory(this, 54, Component.text("Modèle : " + model.getName(), NamedTextColor.DARK_GRAY));
        build();
    }

    private void build() {
        inventory.clear();
        slotAnimMap.clear();

        ItemStack border = createItem(Material.GRAY_STAINED_GLASS_PANE, Component.text(" ", NamedTextColor.GRAY));
        for (int i = 0; i < 9; i++) {
            inventory.setItem(i, border);
            inventory.setItem(i + 45, border);
        }
        for (int i = 9; i < 45; i += 9) {
            inventory.setItem(i, border);
            inventory.setItem(i + 8, border);
        }

        // Spawn Button
        ItemStack spawnItem = createItem(Material.EMERALD_BLOCK, Component.text("Faire apparaître (Spawn)", NamedTextColor.GREEN).decoration(TextDecoration.BOLD, true));
        setLore(spawnItem, List.of(
            Component.text("Invoque le modèle à votre position actuelle.", NamedTextColor.GRAY),
            Component.text("▶ Cliquez pour invoquer", NamedTextColor.YELLOW)
        ));
        inventory.setItem(SLOT_SPAWN, spawnItem);

        // Despawn Button
        ItemStack despawnItem = createItem(Material.BARRIER, Component.text("Faire disparaître (Despawn)", NamedTextColor.RED).decoration(TextDecoration.BOLD, true));
        setLore(despawnItem, List.of(
            Component.text("Supprime toutes les instances actives de ce modèle.", NamedTextColor.GRAY),
            Component.text("▶ Cliquez pour despawner", NamedTextColor.YELLOW)
        ));
        inventory.setItem(SLOT_DESPAWN, despawnItem);

        // Loop Toggle Button
        List<ActiveModelInstance> active = ModelManager.getInstance().getActiveInstances(model.getName());
        boolean isLooping = active.isEmpty() || active.get(0).isLooping();
        ItemStack loopItem = createItem(Material.REPEATER, Component.text("Répétition en boucle (Loop)", NamedTextColor.AQUA).decoration(TextDecoration.BOLD, true));
        setLore(loopItem, List.of(
            Component.text("État actuel : ", NamedTextColor.GRAY).append(
                isLooping ? Component.text("[ACTIVÉE]", NamedTextColor.GREEN) : Component.text("[DÉSACTIVÉE]", NamedTextColor.RED)
            ),
            Component.empty(),
            Component.text("▶ Cliquez pour basculer la boucle", NamedTextColor.YELLOW)
        ));
        inventory.setItem(SLOT_LOOP, loopItem);

        // Animations list
        if (!model.hasAnimations()) {
            ItemStack noAnim = createItem(Material.MINECART, Component.text("Aucune animation", NamedTextColor.GRAY));
            setLore(noAnim, List.of(Component.text("Ce modèle ne contient pas d'animation BDEngine.", NamedTextColor.DARK_GRAY)));
            inventory.setItem(31, noAnim);
        } else {
            int animSlot = 28;
            for (ModelAnimation anim : model.getAnimations().values()) {
                if (animSlot > 34) break;

                boolean isRunningThis = false;
                for (ActiveModelInstance inst : active) {
                    if (inst.isRunning() && inst.getCurrentAnimation() == anim) {
                        isRunningThis = true;
                        break;
                    }
                }

                ItemStack animItem = createItem(
                    isRunningThis ? Material.NETHER_STAR : Material.BLAZE_POWDER,
                    Component.text("Animation : " + anim.getDisplayName(), isRunningThis ? NamedTextColor.GREEN : NamedTextColor.GOLD)
                        .decoration(TextDecoration.BOLD, true)
                );

                List<Component> lore = new ArrayList<>();
                lore.add(Component.text("Statut : ", NamedTextColor.GRAY).append(
                    isRunningThis ? Component.text("EN COURS", NamedTextColor.GREEN) : Component.text("À L'ARRÊT", NamedTextColor.RED)
                ));
                lore.add(Component.text("Durée : ", NamedTextColor.GRAY).append(
                    Component.text((anim.getDurationTicks() / 20.0) + "s (" + anim.getDurationTicks() + " ticks)", NamedTextColor.WHITE)
                ));
                lore.add(Component.text("Pas : ", NamedTextColor.GRAY).append(
                    Component.text(anim.getStepTicks() + " ticks/frame", NamedTextColor.WHITE)
                ));
                lore.add(Component.empty());
                lore.add(Component.text("▶ Clic gauche : Démarrer (Start)", NamedTextColor.GREEN));
                lore.add(Component.text("⏹ Clic droit : Arrêter (Stop)", NamedTextColor.RED));

                setLore(animItem, lore);
                inventory.setItem(animSlot, animItem);
                slotAnimMap.put(animSlot, anim);
                animSlot++;
            }
        }

        // Back Button
        ItemStack backItem = createItem(Material.ARROW, Component.text("◀ Retour à la liste des modèles", NamedTextColor.YELLOW));
        inventory.setItem(SLOT_BACK, backItem);

        // Delete Button
        ItemStack deleteItem = createItem(Material.LAVA_BUCKET, Component.text("Supprimer le modèle", NamedTextColor.RED));
        setLore(deleteItem, List.of(
            Component.text("Supprime définitivement ce modèle du serveur.", NamedTextColor.GRAY)
        ));
        inventory.setItem(SLOT_DELETE, deleteItem);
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
        if (slot == SLOT_SPAWN) {
            ModelManager.getInstance().spawnModel(player, model.getName());
            build();
        } else if (slot == SLOT_DESPAWN) {
            ModelManager.getInstance().despawnModel(player, model.getName());
            build();
        } else if (slot == SLOT_LOOP) {
            ModelManager.getInstance().toggleLoop(model.getName());
            build();
        } else if (slot == SLOT_BACK) {
            new ModelListGui(player).open();
        } else if (slot == SLOT_DELETE) {
            ModelManager.getInstance().deleteModel(model.getName());
            player.sendMessage(Component.text("Modèle '" + model.getName() + "' supprimé.", NamedTextColor.RED));
            new ModelListGui(player).open();
        } else if (slotAnimMap.containsKey(slot)) {
            ModelAnimation anim = slotAnimMap.get(slot);
            if (buttonNum == 1) { // Right click -> stop
                ModelManager.getInstance().stopAnimation(model.getName());
                player.sendMessage(Component.text("Animation '" + anim.getDisplayName() + "' arrêtée.", NamedTextColor.RED));
            } else { // Left click -> start
                List<ActiveModelInstance> active = ModelManager.getInstance().getActiveInstances(model.getName());
                if (active.isEmpty()) {
                    ModelManager.getInstance().spawnModel(player, model.getName());
                }
                ModelManager.getInstance().startAnimation(model.getName(), anim.getKey(), true);
                player.sendMessage(Component.text("Animation '" + anim.getDisplayName() + "' démarrée !", NamedTextColor.GREEN));
            }
            build();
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

    private static void setLore(ItemStack item, List<Component> lore) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.lore(lore);
            item.setItemMeta(meta);
        }
    }
}
