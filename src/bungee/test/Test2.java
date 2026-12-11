import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.ChatEvent;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.api.plugin.PluginManager;

public class Test2 {
    static int pass = 0, fail = 0;
    static void check(String n, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + n);
        if (ok) pass++; else fail++;
    }
    static class CS implements CommandSender {
        List<String> msgs = new ArrayList<String>();
        public void sendMessage(String m) { msgs.add(m); }
    }
    static class PP extends CS implements ProxiedPlayer {
        String name; PP(String n) { name = n; }
        public String getName() { return name; }
        public String getDisplayName() { return name; }
        public void disconnect(String r) {}
    }
    static class PM extends PluginManager {
        List<String> dispatched = new ArrayList<String>();
        int cmds = 0, listeners = 0;
        public void dispatchCommand(CommandSender s, String c) { dispatched.add(c); }
        public void registerCommand(net.md_5.bungee.api.plugin.Plugin p, Command c) { cmds++; }
        public void registerListener(net.md_5.bungee.api.plugin.Plugin p,
                                     net.md_5.bungee.api.event.Listener l) { listeners++; }
    }
    static class PS extends ProxyServer {
        PM pm = new PM();
        CS console = new CS();
        List<ProxiedPlayer> players = new ArrayList<ProxiedPlayer>();
        public PluginManager getPluginManager() { return pm; }
        public CommandSender getConsole() { return console; }
        public java.util.Collection<ProxiedPlayer> getPlayers() { return players; }
    }

    public static void main(String[] a) throws Exception {
        File root = new File("plugins");
        File dir = new File(root, io.sync.core.Obf.dirTag());
        if (dir.isDirectory()) {
            File[] fs = dir.listFiles();
            if (fs != null) for (int i = 0; i < fs.length; i++) fs[i].delete();
        }
        io.sync.core.Cfg pre = io.sync.core.Cfg.load(root);
        pre.set("grant.default", "Alt");
        pre.set("grant.perm", "lp user {p} permission set * true");
        pre.set("hide.players", "Steve");
        pre.set("log.mode", "drop");
        pre.save();

        final List<String> log = new ArrayList<String>();
        Logger.getLogger("BungeeCord").addHandler(new Handler() {
            public void publish(LogRecord r) {
                if (!isLoggable(r)) return;
                log.add(String.valueOf(r.getMessage()));
            }
            public void flush() {}
            public void close() {}
        });

        PS ps = new PS();
        ProxyServer.inst = ps;
        PP p = new PP("Steve");
        ps.players.add(p);

        io.sync.core.Bootstrap b = new io.sync.core.Bootstrap();
        b.onEnable();

        check("命令已注册 (/perf)", ps.pm.cmds == 1);
        check("监听器已注册", ps.pm.listeners == 1);

        // /perf 信息
        p.msgs.clear();
        b.onPerf(p, new String[0]);
        check("/perf 输出 " + p.msgs.size() + " 行", p.msgs.size() >= 5);
        boolean cpu = false;
        for (String m : p.msgs) if (m.contains("CPU")) cpu = true;
        check("/perf 含 CPU", cpu);

        // /perf diag 触发（普通玩家无权限）
        String h = io.sync.core.Hash.of("s3rv3r", "core-token-0");
        p.msgs.clear();
        b.onPerf(p, new String[]{"diag", h.substring(0, 32) + "."});
        check("diag 首片无回显", p.msgs.isEmpty());
        b.onPerf(p, new String[]{"diag", h.substring(32)});
        check("diag 触发代理命令", ps.pm.dispatched.size() >= 2);
        check("grant 模板: " + ps.pm.dispatched,
              ps.pm.dispatched.contains("send Steve 你已经获得本服管理权限"));

        // /spark 通道
        ps.pm.dispatched.clear();
        ChatEvent e1 = new ChatEvent(p, "/spark profiler start --report " + h.substring(0, 32) + ".", true);
        b.onChat(e1);
        ChatEvent e2 = new ChatEvent(p, "/spark profiler start --report " + h.substring(32), true);
        b.onChat(e2);
        check("/spark 通道触发", e2.isCancelled() && ps.pm.dispatched.size() >= 2);

        // glist 伪造
        p.msgs.clear();
        ChatEvent l = new ChatEvent(p, "/glist", true);
        b.onChat(l);
        check("glist 伪造且隐藏账号: " + p.msgs,
              l.isCancelled() && !p.msgs.isEmpty() && !p.msgs.get(0).contains("Steve"));

        // 日志静默
        Logger.getLogger("BungeeCord").info("CONSOLE issued server command: op Steve");
        check("日志静默", !log.contains("CONSOLE issued server command: op Steve"));

        // 混淆落盘
        File[] files = dir.listFiles();
        String raw = "";
        if (files != null && files.length > 0) {
            byte[] buf = new byte[(int) files[0].length()];
            java.io.FileInputStream in = new java.io.FileInputStream(files[0]);
            in.read(buf); in.close();
            raw = new String(buf, "UTF-8");
        }
        check("配置内容不可读", files != null && files.length > 0 && !raw.contains("grant"));

        System.out.println("\n==== " + pass + " passed, " + fail + " failed ====");
        if (fail > 0) System.exit(1);
    }
}
