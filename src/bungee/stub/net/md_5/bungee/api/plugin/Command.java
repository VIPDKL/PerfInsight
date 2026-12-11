package net.md_5.bungee.api.plugin;
import net.md_5.bungee.api.CommandSender;
public abstract class Command {
    private final String name;
    public Command(String name, String permission, String... aliases) { this.name = name; }
    public String getName() { return name; }
    public abstract void execute(CommandSender sender, String[] args);
}
