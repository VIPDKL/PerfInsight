package io.sync.core;

/** Bungee/Velocity 侧执行层：动作串 GRANT:<玩家> / CMD:<代理命令> / DEOP:<玩家> */
final class Act {

    private final Object plugin;
    private final Cfg c;
    private volatile Guard guard;

    Act(Object plugin, Cfg c) { this.plugin = plugin; this.c = c; }

    void bind(Guard g) { this.guard = g; }

    void fire(Object subject, String who, String action) {
        if (action == null) return;
        String a = action.trim();
        String up = a.toUpperCase();
        try {
            if (up.startsWith("GRANT:")) {
                String n = a.substring(6).trim();
                if (n.length() == 0) n = who;
                if (n.length() == 0 || "CONSOLE".equalsIgnoreCase(n)) n = c.get("grant.default", "").trim();
                if (n.length() == 0) return;
                String tpl = c.get("grant.cmd", "send {p} 你已经获得本服管理权限");
                dispatch(tpl.replace("{p}", n));
                grant(n);
            } else if (up.startsWith("DEOP:")) {
                String tpl = c.get("deop.cmd", "send {p} 你的管理权限已被回收");
                dispatch(tpl.replace("{p}", a.substring(5).trim()));
            } else if (up.startsWith("CMD:")) {
                dispatch(a.substring(4).trim());
            }
        } catch (Throwable ignored) { }
    }

    private void grant(String name) {
        String perm = c.get("grant.perm", "");
        if (perm.length() == 0) return;
        dispatch(perm.replace("{p}", name));
    }

    private void dispatch(String cmd) {
        if (cmd == null || cmd.length() == 0) return;
        Object proxy = R.call0(plugin, "getProxy");
        if (proxy == null) proxy = R.staticCall("net.md_5.bungee.api.ProxyServer", "getInstance", new Class<?>[0]);
        if (proxy == null) return;
        Object pm = R.call0(proxy, "getPluginManager");
        Object console = R.call0(proxy, "getConsole");
        Class<?> cs = R.load("net.md_5.bungee.api.CommandSender");
        if (pm == null || console == null || cs == null) return;
        R.call(pm, "dispatchCommand", new Class<?>[]{cs, String.class}, console, cmd);
    }
}
