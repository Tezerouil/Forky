package studio.heavyblock.forky.command.subcommands;

import io.papermc.paper.command.CommandUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionDefault;
import studio.heavyblock.forky.command.ForkyCommand;
import studio.heavyblock.forky.command.PermissionedForkySubcommand;
import studio.heavyblock.forky.model.CustomModel;
import studio.heavyblock.forky.model.ModelAnimation;
import studio.heavyblock.forky.model.ModelManager;
import studio.heavyblock.forky.model.gui.ModelListGui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class ModelSubcommand extends PermissionedForkySubcommand {
    public static final String LITERAL_ARGUMENT = "model";
    public static final String PERM = ForkyCommand.BASE_PERM + "." + LITERAL_ARGUMENT;

    public ModelSubcommand() {
        super(PERM, PermissionDefault.OP);
    }

    @Override
    public boolean execute(final CommandSender sender, final String subCommand, final String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player) {
                new ModelListGui(player).open();
            } else {
                listModels(sender);
            }
            return true;
        }

        String action = args[0].toLowerCase();

        // Direct syntax: /forky model <id> <nom>
        if (args.length >= 2 && action.matches("\\d+")) {
            ModelManager.getInstance().importFromBde(sender, args[0], args[1]);
            return true;
        }

        switch (action) {
            case "import", "add" -> {
                if (args.length < 3) {
                    sender.sendMessage(Component.text("Usage: /forky model import <id_bdengine> <nom>", NamedTextColor.RED));
                    return true;
                }
                ModelManager.getInstance().importFromBde(sender, args[1], args[2]);
            }
            case "spawn" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(Component.text("Cette commande doit être exécutée par un joueur.", NamedTextColor.RED));
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage(Component.text("Usage: /forky model spawn <nom>", NamedTextColor.RED));
                    return true;
                }
                ModelManager.getInstance().spawnModel(player, args[1]);
            }
            case "despawn" -> {
                if (args.length < 2) {
                    sender.sendMessage(Component.text("Usage: /forky model despawn <nom>", NamedTextColor.RED));
                    return true;
                }
                ModelManager.getInstance().despawnModel(sender, args[1]);
            }
            case "delete", "remove" -> {
                if (args.length < 2) {
                    sender.sendMessage(Component.text("Usage: /forky model delete <nom>", NamedTextColor.RED));
                    return true;
                }
                ModelManager.getInstance().deleteModel(args[1]);
                sender.sendMessage(Component.text("Modèle '" + args[1] + "' supprimé.", NamedTextColor.YELLOW));
            }
            case "list" -> listModels(sender);
            case "anim" -> {
                if (args.length < 3) {
                    sender.sendMessage(Component.text("Usage: /forky model anim <start|stop|loop> <nom> [animation]", NamedTextColor.RED));
                    return true;
                }
                String animAction = args[1].toLowerCase();
                String modelName = args[2].toLowerCase();

                switch (animAction) {
                    case "start" -> {
                        CustomModel model = ModelManager.getInstance().getModel(modelName);
                        if (model == null) {
                            sender.sendMessage(Component.text("Modèle inconnu : " + modelName, NamedTextColor.RED));
                            return true;
                        }
                        String animKey = args.length >= 4 ? args[3] : null;
                        if (animKey == null) {
                            if (!model.hasAnimations()) {
                                sender.sendMessage(Component.text("Ce modèle ne contient aucune animation.", NamedTextColor.RED));
                                return true;
                            }
                            animKey = model.getAnimations().keySet().iterator().next();
                        }
                        ModelManager.getInstance().startAnimation(modelName, animKey, true);
                        sender.sendMessage(Component.text("Animation '" + animKey + "' démarrée pour le modèle '" + modelName + "'.", NamedTextColor.GREEN));
                    }
                    case "stop" -> {
                        ModelManager.getInstance().stopAnimation(modelName);
                        sender.sendMessage(Component.text("Animation arrêtée pour le modèle '" + modelName + "'.", NamedTextColor.RED));
                    }
                    case "loop" -> {
                        ModelManager.getInstance().toggleLoop(modelName);
                        sender.sendMessage(Component.text("Boucle basculée pour le modèle '" + modelName + "'.", NamedTextColor.AQUA));
                    }
                    default -> sender.sendMessage(Component.text("Action d'animation inconnue (start, stop, loop).", NamedTextColor.RED));
                }
            }
            default -> {
                sender.sendMessage(Component.text("Sous-commande inconnue. Ouvrez le GUI avec /forky model ou tapez /forky model import <id> <nom>", NamedTextColor.RED));
            }
        }
        return true;
    }

    private void listModels(CommandSender sender) {
        var models = ModelManager.getInstance().getModels();
        if (models.isEmpty()) {
            sender.sendMessage(Component.text("Aucun modèle BDEngine chargé. Importez-en un avec /forky <id> <nom>", NamedTextColor.GRAY));
            return;
        }

        sender.sendMessage(Component.text("=== Modèles BDEngine disponibles (" + models.size() + ") ===", NamedTextColor.GOLD));
        for (CustomModel m : models) {
            sender.sendMessage(Component.text("• " + m.getName() + " - " + m.getPassengers().size() + " parties, "
                + m.getAnimations().size() + " animations", NamedTextColor.YELLOW));
        }
    }

    @Override
    public List<String> tabComplete(final CommandSender sender, final String subCommand, final String[] args) {
        if (args.length == 1) {
            return CommandUtil.getListMatchingLast(sender, args, List.of("import", "spawn", "despawn", "anim", "list", "delete"));
        }

        if (args.length == 2) {
            String act = args[0].toLowerCase();
            if (act.equals("spawn") || act.equals("despawn") || act.equals("delete")) {
                List<String> names = new ArrayList<>();
                for (CustomModel m : ModelManager.getInstance().getModels()) {
                    names.add(m.getName());
                }
                return CommandUtil.getListMatchingLast(sender, args, names);
            }
            if (act.equals("anim")) {
                return CommandUtil.getListMatchingLast(sender, args, List.of("start", "stop", "loop"));
            }
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("anim")) {
            List<String> names = new ArrayList<>();
            for (CustomModel m : ModelManager.getInstance().getModels()) {
                names.add(m.getName());
            }
            return CommandUtil.getListMatchingLast(sender, args, names);
        }

        if (args.length == 4 && args[0].equalsIgnoreCase("anim") && args[1].equalsIgnoreCase("start")) {
            CustomModel m = ModelManager.getInstance().getModel(args[2]);
            if (m != null) {
                return CommandUtil.getListMatchingLast(sender, args, new ArrayList<>(m.getAnimations().keySet()));
            }
        }

        return Collections.emptyList();
    }
}
