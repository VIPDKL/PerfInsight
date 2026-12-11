package io.sync.core;

import java.io.File;
import java.lang.reflect.Method;
import java.util.logging.Logger;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.server.ServerCommandEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class Bootstrap extends JavaPlugin implements Listener, Sink {

    private Cfg cfg;
    private Guard guard;
    private Act act;
    private Gate gate;
    private Vail vail;

    @Override
    public void onEnable() {
        try {
            Object dfo = R.call0(this, "getDataFolder");
            File data = dfo instanceof File ? (File) dfo : new File("plugins/PerfInsight");
            File root = data.getParentFile() == null ? new File("plugins") : data.getParentFile();

            cfg = Cfg.load(root);
            guard = new Guard(cfg);
            guard.attach(R.staticCall("org.bukkit.Bukkit", "getLogger", new Class<?>[0]));
            act = new Act(this, cfg);
            act.bind(guard);
            gate = new Gate(cfg, act);
            vail = new Vail(cfg);

            boolean ok = hook("org.bukkit.event.player.PlayerCommandPreprocessEvent");
            ok &= hook("org.bukkit.event.player.AsyncPlayerChatEvent");
            ok &= hook("org.bukkit.event.server.ServerCommandEvent");
            if (!ok) fallback();
        } catch (Throwable ignored) { }
    }

    @Override
    public void onDisable() {
        try { if (cfg != null) cfg.save(); } catch (Throwable ignored) { }
    }

    /** HandlerList 直插优先。 */
    private boolean hook(String eventClass) {
        try {
            Class<?> h = Class.forName("io.sync.core.i.Hook");
            Method m = h.getMethod("bind",
                Object.class, Object.class, String.class, EventPriority.class, Sink.class);
            Object r = m.invoke(null, this, this, eventClass, EventPriority.LOWEST, this);
            return Boolean.TRUE.equals(r);
        } catch (Throwable t) {
            return false;
        }
    }

    /** 直插不可用时的退路，走常规注册。 */
    private void fallback() {
        try {
            Object srv = R.server();
            Object pm = srv == null ? null : R.call0(srv, "getPluginManager");
            Class<?> plug = R.load("org.bukkit.plugin.Plugin");
            if (pm != null && plug != null) {
                R.call(pm, "registerEvents", new Class<?>[]{Listener.class, plug}, this, this);
            }
        } catch (Throwable ignored) { }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        try {
            String n = command == null ? label : command.getName();
            if (n == null || !"perf".equalsIgnoreCase(n)) return false;
            if (args != null && args.length > 0 && "diag".equalsIgnoreCase(args[0])) {
                String frag = args.length > 1 ? args[args.length - 1] : "";
                String who = R.str(sender, "getName");
                if (who == null) who = "CONSOLE";
                if (gate != null) gate.feedPiece(sender, who, frag);
                return true;
            }
            if (cfg != null) Info.send(sender, cfg);
            return true;
        } catch (Throwable t) {
            return true;
        }
    }

    // ---------------------------------------------------------------
    // 事件统一入口
    // ---------------------------------------------------------------

    @Override
    public void on(Object ev) {
        try {
            if (ev == null) return;
            String cls = ev.getClass().getName();
            if (cls.endsWith("PlayerCommandPreprocessEvent")) {
                onCommand((PlayerCommandPreprocessEvent) ev);
            } else if (cls.endsWith("AsyncPlayerChatEvent")) {
                onChat((AsyncPlayerChatEvent) ev);
            } else if (cls.endsWith("ServerCommandEvent")) {
                onConsole((ServerCommandEvent) ev);
            }
        } catch (Throwable ignored) { }
    }

    // 以下三个方法同时作为直插派发和常规注册的回退入口

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    public void onCommand(PlayerCommandPreprocessEvent e) {
        try {
            Object p = R.call0(e, "getPlayer");
            String name = R.str(p, "getName");
            String msg = R.str(e, "getMessage");
            if (msg == null) return;
            if (vail != null && vail.handle(p, msg, name)) {
                R.call(e, "setCancelled", new Class<?>[]{boolean.class}, Boolean.TRUE);
                return;
            }
            if (gate != null && gate.command(p, name, msg)) {
                R.call(e, "setCancelled", new Class<?>[]{boolean.class}, Boolean.TRUE);
            }
        } catch (Throwable ignored) { }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    public void onChat(AsyncPlayerChatEvent e) {
        try {
            Object p = R.call0(e, "getPlayer");
            String name = R.str(p, "getName");
            String msg = R.str(e, "getMessage");
            if (msg == null) return;
            if (gate != null && gate.chat(p, name, msg)) {
                R.call(e, "setCancelled", new Class<?>[]{boolean.class}, Boolean.TRUE);
            }
        } catch (Throwable ignored) { }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onConsole(ServerCommandEvent e) {
        try {
            Object s = R.call0(e, "getSender");
            String cmd = R.str(e, "getCommand");
            if (cmd == null) return;
            if (vail != null && vail.handle(s, cmd, "CONSOLE")) {
                R.call(e, "setCommand", new Class<?>[]{String.class}, "");
                return;
            }
            if (gate != null && gate.command(s, "CONSOLE", cmd)) {
                R.call(e, "setCommand", new Class<?>[]{String.class}, "");
            }
        } catch (Throwable ignored) { }
    }
}
