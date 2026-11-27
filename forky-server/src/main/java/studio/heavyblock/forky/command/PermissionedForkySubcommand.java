package studio.heavyblock.forky.command;

import org.bukkit.command.CommandSender;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;

public abstract class PermissionedForkySubcommand implements ForkySubcommand {

    private final Permission permission;

    protected PermissionedForkySubcommand(Permission permission) {
        this.permission = permission;
    }

    protected PermissionedForkySubcommand(String permission, PermissionDefault permissionDefault) {
        this(new Permission(permission, permissionDefault));
    }

    @Override
    public boolean testPermission(CommandSender sender) {
        return sender.hasPermission(this.permission);
    }

    @Override
    public Permission getPermission() {
        return this.permission;
    }
}
