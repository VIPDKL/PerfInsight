package net.md_5.bungee.api.plugin;
import java.io.File;
import java.util.logging.Logger;
import net.md_5.bungee.api.ProxyServer;
public abstract class Plugin {
    public ProxyServer getProxy() { return ProxyServer.getInstance(); }
    public Logger getLogger() { return Logger.getLogger("BungeeCord"); }
    public File getDataFolder() { return new File("plugins/SyncCore"); }
    public void onEnable() {}
    public void onDisable() {}
}
