package studio.heavyblock.forky.command;

import net.minecraft.server.MinecraftServer;
import org.bukkit.command.Command;
import org.bukkit.craftbukkit.util.permissions.CraftDefaultPermissions;

import java.util.HashMap;
import java.util.Map;

public final class ForkyCommands {

    public static final String COMMAND_BASE_PERM = "forky.command";

    private ForkyCommands() {
    }

    private static final Map<String, Command> COMMANDS = new HashMap<>();

    static {
        COMMANDS.put(ForkyCommand.COMMAND_LABEL, new ForkyCommand());
    }

    public static void registerCommands(final MinecraftServer server) {
        COMMANDS.forEach((s, command) -> server.server.getCommandMap().register(s, "Forky", command));
        studio.heavyblock.forky.model.ModelManager.getInstance().init(server);
    }
}
