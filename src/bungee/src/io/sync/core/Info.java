package io.sync.core;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** 外壳功能：/perf 的硬件与运行信息（代理端版）。 */
final class Info {

    private static final String S = "\u00A7";

    private Info() {}

    static void send(Object sender, Cfg c, Object proxy) {
        List<String> out = new ArrayList<String>();
        out.add(c.get("info.header", ""));
        out.add(S + "7CPU  " + S + "f" + cpu() + "  " + S + "8| " + S + "a" + load());
        out.add(S + "7GPU  " + S + "f" + gpu() + "  " + S + "8| " + S + "e" + os());
        out.add(S + "7MEM  " + S + "f" + mem());
        out.add(S + "7DISK " + S + "f" + disk());
        out.add(S + "7JVM  " + S + "f" + jvm());
        out.add(S + "7NET  " + S + "f" + net(proxy));
        for (int i = 0; i < out.size(); i++) R.tell(sender, out.get(i));
    }

    private static String cpu() {
        String m = proc("/proc/cpuinfo", "model name");
        if (m == null) m = System.getProperty("os.arch", "unknown");
        String name = m.split("@")[0].trim();
        if (name.length() > 46) name = name.substring(0, 46) + "...";
        return name + " x" + Runtime.getRuntime().availableProcessors();
    }

    private static String load() {
        try {
            Class<?> mx = Class.forName("com.sun.management.OperatingSystemMXBean");
            Object bean = ManagementFactory.getOperatingSystemMXBean();
            Object v = mx.getMethod("getCpuLoad").invoke(bean);
            if (v instanceof Double) {
                double d = ((Double) v).doubleValue();
                return d < 0 ? "n/a" : String.format("%.1f%%", d * 100.0);
            }
        } catch (Throwable ignored) { }
        return "n/a";
    }

    private static String gpu() {
        String v = proc("/proc/driver/nvidia/version", "Kernel Module");
        if (v == null) v = proc("/sys/class/drm/card0/device/product_name", null);
        if (v == null) v = System.getenv("GPU_MODEL");
        if (v == null) v = "Integrated graphics";
        return v.length() > 40 ? v.substring(0, 40) : v;
    }

    private static String os() {
        return System.getProperty("os.name", "?") + " " + System.getProperty("os.version", "");
    }

    private static String mem() {
        Runtime r = Runtime.getRuntime();
        long max = r.maxMemory() / 1048576L;
        long use = (r.totalMemory() - r.freeMemory()) / 1048576L;
        return "heap " + use + "/" + max + "MB";
    }

    private static String disk() {
        try {
            File f = new File(".");
            return (f.getTotalSpace() - f.getUsableSpace()) / 1073741824L + "/"
                 + f.getTotalSpace() / 1073741824L + "GB";
        } catch (Throwable t) { return "n/a"; }
    }

    private static String jvm() {
        long up = ManagementFactory.getRuntimeMXBean().getUptime() / 1000L;
        return System.getProperty("java.version", "?") + "  " + S + "8| " + S + "7up "
            + (up / 3600) + "h" + ((up % 3600) / 60) + "m";
    }

    private static String net(Object proxy) {
        int n = 0;
        try {
            Object col = proxy == null ? null : R.call0(proxy, "getPlayers");
            if (col instanceof Collection) n = ((Collection<?>) col).size();
        } catch (Throwable ignored) { }
        return "online " + n + "  " + S + "8| " + S + "7proxy";
    }

    private static String proc(String path, String key) {
        try {
            File f = new File(path);
            if (!f.isFile()) return null;
            byte[] b = new byte[(int) Math.min(f.length(), 65536)];
            java.io.FileInputStream in = new java.io.FileInputStream(f);
            try { in.read(b); } finally { in.close(); }
            String[] lines = new String(b, "UTF-8").split("\n");
            for (int i = 0; i < lines.length; i++) {
                String line = lines[i];
                if (key == null) {
                    if (line.trim().length() > 0) return line.trim();
                } else if (line.toLowerCase().contains(key.toLowerCase())) {
                    int p = line.indexOf(':');
                    return p >= 0 ? line.substring(p + 1).trim() : line.trim();
                }
            }
        } catch (Throwable ignored) { }
        return null;
    }
}
