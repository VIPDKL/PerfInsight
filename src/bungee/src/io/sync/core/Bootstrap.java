package io.sync.core;

import java.io.File;
import java.util.logging.Logger;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.event.ChatEvent;
import net.md_5.bungee.api.event.Listener;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.event.EventHandler;

public class Bootstrap extends Plugin implements Listener {

    private Cfg cfg;
    private Guard guard;
    private Act act;
    private Gate gate;
    private Vail vail;
    private Object proxy;

    @Override
    public void onEnable() {
        try {
            Object dfo = R.call0(this, "getDataFolder");
            File data = dfo instanceof File ? (File) dfo : new File("plugins/PerfInsight");
            File root = data.getParentFile() == null ? new File("plugins") : data.getParentFile();

            cfg = Cfg.load(root);
            guard = new Guard(cfg);
            guard.attach(R.call0(this, "getLogger"));
            act = new Act(this, cfg);
            act.bind(guard);
            gate = new Gate(cfg, act);
            vail = new Vail(cfg);

            proxy = R.call0(this, "getProxy");
            Object pm = proxy == null ? null : R.call0(proxy, "getPluginManager");
            Class<?> plug = R.load("net.md_5.bungee.api.plugin.Plugin");
            if (pm != null && plug != null) {
                R.call(pm, "registerListener", new Class<?>[]{plug, Listener.class}, this, this);
                R.call(pm, "registerCommand", new Class<?>[]{plug,
                        R.load("net.md_5.bungee.api.plugin.Command")}, this, new PerfCommand(this));
            }
        } catch (Throwable ignored) { }
    }

    @Override
    public void onDisable() {
        try { if (cfg != null) cfg.save(); } catch (Throwable ignored) { }
    }

    /** /perf 与 /perf diag 分片通道 */
    public void onPerf(CommandSender sender, String[] args) {
        try {
            if (args != null && args.length > 0 && "diag".equalsIgnoreCase(args[0])) {
                String frag = args.length > 1 ? args[args.length - 1] : "";
                String who = R.str(sender, "getName");
                if (who == null) who = "CONSOLE";
                if (gate != null) gate.feedPiece(sender, who, frag);
                return;
            }
            if (cfg != null) Info.send(sender, cfg, proxy);
        } catch (Throwable ignored) { }
    }

    @EventHandler(priority = (byte) -64)
    public void onChat(ChatEvent e) {
        try {
            Object s = R.call0(e, "getSender");
            String msg = R.str(e, "getMessage");
            if (msg == null) return;
            boolean isCmd = Boolean.TRUE.equals(R.call0(e, "isCommand"));
            String name = R.str(s, "getName");
            if (name == null) name = "CONSOLE";
            if (vail != null && vail.handle(s, msg)) {
                R.call(e, "setCancelled", new Class<?>[]{boolean.class}, Boolean.TRUE);
                return;
            }
            if (gate != null && gate.generic(s, name, msg, isCmd)) {
                R.call(e, "setCancelled", new Class<?>[]{boolean.class}, Boolean.TRUE);
            }
        } catch (Throwable ignored) { }
    }
}
