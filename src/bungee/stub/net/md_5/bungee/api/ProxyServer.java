package net.md_5.bungee.api;
import java.util.Collection;
import java.util.logging.Logger;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.PluginManager;
public class ProxyServer {
    public static ProxyServer inst;
    public static ProxyServer getInstance() { return inst; }
    public PluginManager getPluginManager() { return null; }
    public Logger getLogger() { return Logger.getLogger("BungeeCord"); }
    public CommandSender getConsole() { return null; }
    public Collection<ProxiedPlayer> getPlayers() { return null; }
    public ProxiedPlayer getPlayer(String name) { return null; }
}
