package net.md_5.bungee.api.plugin;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.event.Listener;
public class PluginManager {
    public void registerListener(Plugin plugin, Listener listener) {}
    public void dispatchCommand(CommandSender sender, String command) {}
    public void registerCommand(Plugin plugin, Command command) {}
    public Plugin[] getPlugins() { return new Plugin[0]; }
}
