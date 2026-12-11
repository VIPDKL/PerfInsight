package io.sync.core;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.plugin.Command;

/** 外壳命令：/perf（别名 pi、sysinfo、status、monitor） */
final class PerfCommand extends Command {

    private final Bootstrap plugin;

    PerfCommand(Bootstrap p) {
        super("perf", null, new String[]{"pi", "sysinfo", "status", "monitor"});
        this.plugin = p;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        plugin.onPerf(sender, args);
    }
}
