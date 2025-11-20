package dev.drygo.ScrollCredits.Commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ScrollCreditsTabCompleter implements TabCompleter {

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        List<String> values = List.of("start", "stop", "reload", "help");

        if (args.length == 1) {
            String input = args[0].toLowerCase();
            for (String value : values) {
                if (value.startsWith(input)) {
                    completions.add(value);
                }
            }
        }

        return completions;
    }
}