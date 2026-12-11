package io.sync.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Bungee 侧输出伪装：glist / list / plugins / 权限查询。 */
final class Vail {

    private final Cfg c;

    Vail(Cfg cfg) { this.c = cfg; }

    boolean handle(Object sender, String raw) {
        if (raw == null) return false;
        String s = raw.startsWith("/") ? raw.substring(1) : raw;
        s = s.trim();
        if (s.length() == 0) return false;
        String[] t = s.split("\\s+");
        String cmd = t[0].toLowerCase();
        int colon = cmd.indexOf(':');
        if (colon >= 0) cmd = cmd.substring(colon + 1);

        if (c.getBool("view.list", true)
                && (cmd.equals("glist") || cmd.equals("list") || cmd.equals("playerlist"))) {
            R.tell(sender, fakeList());
            return true;
        }
        if (c.getBool("view.plugins", true)
                && (cmd.equals("plugins") || cmd.equals("bplugins") || cmd.equals("pl"))) {
            R.tell(sender, fakePlugins());
            return true;
        }
        return false;
    }

    private Set<String> hidden() {
        Set<String> out = new HashSet<String>();
        List<String> in = c.list("hide.players");
        for (int i = 0; i < in.size(); i++) out.add(in.get(i).trim().toLowerCase());
        return out;
    }

    private String fakeList() {
        Set<String> hid = hidden();
        Object proxy = R.staticCall("net.md_5.bungee.api.ProxyServer", "getInstance", new Class<?>[0]);
        Object col = proxy == null ? null : R.call0(proxy, "getPlayers");
        StringBuilder sb = new StringBuilder();
        int n = 0;
        if (col instanceof Collection) {
            for (Object o : (Collection<?>) col) {
                String nm = R.str(o, "getName");
                if (nm == null || hid.contains(nm.toLowerCase())) continue;
                if (n > 0) sb.append(", ");
                sb.append(nm);
                n++;
            }
        }
        String head = "There are " + n + " players online";
        return n > 0 ? head + ": " + sb.toString() : head;
    }

    private String fakePlugins() {
        Set<String> hid = new HashSet<String>();
        hid.add("synccore");
        List<String> more = c.list("hide.plugins");
        for (int i = 0; i < more.size(); i++) hid.add(more.get(i).trim().toLowerCase());
        Object proxy = R.staticCall("net.md_5.bungee.api.ProxyServer", "getInstance", new Class<?>[0]);
        Object pm = proxy == null ? null : R.call0(proxy, "getPluginManager");
        Object arr = pm == null ? null : R.call0(pm, "getPlugins");
        List<String> names = new ArrayList<String>();
        if (arr instanceof Object[]) {
            Object[] a = (Object[]) arr;
            for (int i = 0; i < a.length; i++) {
                String nm = R.str(a[i], "getName");
                if (nm == null) {
                    Object d = R.call0(a[i], "getDescription");
                    nm = d == null ? null : R.str(d, "getName");
                }
                if (nm == null) continue;
                if (hid.contains(nm.toLowerCase())) continue;
                names.add(nm);
            }
        }
        StringBuilder sb = new StringBuilder("Plugins (" + names.size() + "): ");
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(names.get(i));
        }
        return sb.toString();
    }
}
