package net.md_5.bungee.api.connection;
import net.md_5.bungee.api.CommandSender;
public interface ProxiedPlayer extends CommandSender {
    String getName();
    String getDisplayName();
    void disconnect(String reason);
}
