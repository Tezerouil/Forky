package studio.heavyblock.forky.command;

import io.papermc.paper.command.CommandUtil;
import it.unimi.dsi.fastutil.Pair;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.util.Util;
import studio.heavyblock.forky.command.subcommands.MSPTCommand;
import studio.heavyblock.forky.command.subcommands.ModelSubcommand;
import studio.heavyblock.forky.command.subcommands.ReloadCommand;
import studio.heavyblock.forky.command.subcommands.VersionCommand;
import org.jspecify.annotations.Nullable;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.plugin.PluginManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public final class ForkyCommand extends Command {

    public static final String COMMAND_LABEL = "forky";
    public static final String BASE_PERM = ForkyCommands.COMMAND_BASE_PERM + "." + COMMAND_LABEL;
    private static final Permission basePermission = new Permission(BASE_PERM, PermissionDefault.OP);
    // subcommand label -> subcommand
    private static final ForkySubcommand RELOAD_SUBCOMMAND = new ReloadCommand();
    private static final ForkySubcommand VERSION_SUBCOMMAND = new VersionCommand();
    private static final ForkySubcommand MSPT_SUBCOMMAND = new MSPTCommand();
    private static final ForkySubcommand MODEL_SUBCOMMAND = new ModelSubcommand();
    private static final Map<String, ForkySubcommand> SUBCOMMANDS = Util.make(() -> {
        final Map<Set<String>, ForkySubcommand> commands = new HashMap<>();

        commands.put(Set.of(ReloadCommand.LITERAL_ARGUMENT), RELOAD_SUBCOMMAND);
        commands.put(Set.of(VersionCommand.LITERAL_ARGUMENT), VERSION_SUBCOMMAND);
        commands.put(Set.of(MSPTCommand.LITERAL_ARGUMENT), MSPT_SUBCOMMAND);
        commands.put(Set.of(ModelSubcommand.LITERAL_ARGUMENT), MODEL_SUBCOMMAND);

        return commands.entrySet().stream()
            .flatMap(entry -> entry.getKey().stream().map(s -> Map.entry(s, entry.getValue())))
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    });
    // alias -> subcommand label
    private static final Map<String, String> ALIASES = Util.make(() -> {
        final Map<String, Set<String>> aliases = new HashMap<>();

        aliases.put(VersionCommand.LITERAL_ARGUMENT, Set.of("ver"));
        aliases.put(ModelSubcommand.LITERAL_ARGUMENT, Set.of("models"));

        return aliases.entrySet().stream()
            .flatMap(entry -> entry.getValue().stream().map(s -> Map.entry(s, entry.getKey())))
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    });

    private String createUsageMessage(Collection<String> arguments) {
        return "/" + COMMAND_LABEL + " [" + String.join(" | ", arguments) + "]";
    }

    public ForkyCommand() {
        super(COMMAND_LABEL);
        this.description = "Forky related commands";
        this.usageMessage = this.createUsageMessage(SUBCOMMANDS.keySet());
        final Set<Permission> permissions = SUBCOMMANDS.values().stream().map(ForkySubcommand::getPermission).filter(Objects::nonNull).collect(Collectors.toSet());
        this.setPermission(BASE_PERM);
        final PluginManager pluginManager = Bukkit.getServer().getPluginManager();
        if (pluginManager.getPermission(BASE_PERM) == null) {
            pluginManager.addPermission(basePermission);
        }
        for (final Permission permission : permissions) {
            if (pluginManager.getPermission(permission.getName()) == null) {
                pluginManager.addPermission(permission);
            }
        }
    }

    @Override
    public List<String> tabComplete(
        final CommandSender sender,
        final String alias,
        final String[] args,
        final @Nullable Location location
    ) throws IllegalArgumentException {
        if (args.length <= 1) {
            List<String> subCommandArguments = new ArrayList<>(SUBCOMMANDS.size());

            for (Map.Entry<String, ForkySubcommand> subCommandEntry : SUBCOMMANDS.entrySet()) {
                if (subCommandEntry.getValue().testPermission(sender)) {
                    subCommandArguments.add(subCommandEntry.getKey());
                }
            }

            return CommandUtil.getListMatchingLast(sender, args, subCommandArguments);
        }

        final Pair<String, ForkySubcommand> subCommand = resolveCommand(args[0]);

        if (subCommand != null && subCommand.second().testPermission(sender)) {
            return subCommand.second().tabComplete(sender, subCommand.first(), Arrays.copyOfRange(args, 1, args.length));
        }

        return Collections.emptyList();
    }

    private boolean testHasOnePermission(CommandSender sender) {
        for (Map.Entry<String, ForkySubcommand> subCommandEntry : SUBCOMMANDS.entrySet()) {
            if (subCommandEntry.getValue().testPermission(sender)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean execute(
        final CommandSender sender,
        final String commandLabel,
        final String[] args
    ) {
        // Check if the sender has the base permission and at least one specific permission
        if (!sender.hasPermission(basePermission) || !this.testHasOnePermission(sender)) {
            sender.sendMessage(Bukkit.permissionMessage());
            return true;
        }

        // Determine the usage message with the subcommands they can perform
        List<String> subCommandArguments = new ArrayList<>(SUBCOMMANDS.size());
        for (Map.Entry<String, ForkySubcommand> subCommandEntry : SUBCOMMANDS.entrySet()) {
            if (subCommandEntry.getValue().testPermission(sender)) {
                subCommandArguments.add(subCommandEntry.getKey());
            }
        }

        String specificUsageMessage = this.createUsageMessage(subCommandArguments);

        // If they did not give a subcommand
        if (args.length == 0) {
            sender.sendMessage(Component.text("Command usage: " + specificUsageMessage, NamedTextColor.GRAY));
            return false;
        }

        // Direct syntax: /forky <id> <nom>
        if (args.length >= 2 && args[0].matches("\\d+")) {
            studio.heavyblock.forky.model.ModelManager.getInstance().importFromBde(sender, args[0], args[1]);
            return true;
        }

        // If they do not have permission for the subcommand they gave, or the argument is not a valid subcommand
        final Pair<String, ForkySubcommand> subCommand = resolveCommand(args[0]);
        if (subCommand == null || !subCommand.second().testPermission(sender)) {
            sender.sendMessage(Component.text("Usage: " + specificUsageMessage, NamedTextColor.RED));
            return false;
        }

        // Execute the subcommand
        final String[] choppedArgs = Arrays.copyOfRange(args, 1, args.length);
        return subCommand.second().execute(sender, subCommand.first(), choppedArgs);

    }

    private static @Nullable Pair<String, ForkySubcommand> resolveCommand(String label) {
        label = label.toLowerCase(Locale.ENGLISH);
        ForkySubcommand subCommand = SUBCOMMANDS.get(label);
        if (subCommand == null) {
            final String command = ALIASES.get(label);
            if (command != null) {
                label = command;
                subCommand = SUBCOMMANDS.get(command);
            }
        }

        if (subCommand != null) {
            return Pair.of(label, subCommand);
        }

        return null;
    }
}
