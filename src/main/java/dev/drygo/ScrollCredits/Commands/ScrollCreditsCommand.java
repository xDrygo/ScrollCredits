package dev.drygo.ScrollCredits.Commands;

import dev.drygo.ScrollCredits.Managers.ConfigManager;
import dev.drygo.ScrollCredits.Managers.CreditsConfigManager;
import dev.drygo.ScrollCredits.Managers.CreditsManager;
import dev.drygo.ScrollCredits.ScrollCredits;
import dev.drygo.ScrollCredits.Utils.ChatUtils;
import dev.drygo.ScrollCredits.Utils.LoadUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ScrollCreditsCommand implements CommandExecutor {
    private final ScrollCredits plugin;

    public ScrollCreditsCommand(ScrollCredits plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatUtils.getMessage("commands.usage", null));
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "start" -> {
                handleStart(sender);
            }
            case "stop" -> {
                handleStop(sender);
            }
            case "reload" -> {
                handleReload(sender);
            }
            case "help" -> {
                List<String> helpMessage = ConfigManager.getMessageConfig().getStringList("commands.help");

                for (String line : helpMessage) {
                    line = ChatUtils.formatColor(line);
                    sender.sendMessage(line);
                }
            }
            default -> {
                sender.sendMessage(ChatUtils.getMessage("commands.usage", null));
                return true;
            }
        }
        return false;
    }

    private void handleStart(@NotNull CommandSender sender) {
        if (CreditsManager.hasActiveCredits()) {
            sender.sendMessage(ChatUtils.getMessage("commands.start.already", null));
            return;
        }
        CreditsManager.startCredits();
        sender.sendMessage(ChatUtils.getMessage("commands.start.success", null));
    }

    private void handleStop(@NotNull CommandSender sender) {
        if (!CreditsManager.hasActiveCredits()) {
            sender.sendMessage(ChatUtils.getMessage("commands.stop.already", null));
            return;
        }
        CreditsManager.stopCredits();
        sender.sendMessage(ChatUtils.getMessage("commands.stop.success", null));
    }

    private void handleReload(CommandSender sender) {
        Player target = (sender instanceof Player) ? (Player) sender : null;
        try {
            LoadUtils.loadFiles();
            CreditsConfigManager.init(plugin);
        } catch (Exception e) {
            sender.sendMessage(ChatUtils.getMessage("commands.reload.error", target));
            return;
        }
        sender.sendMessage(ChatUtils.getMessage("commands.reload.success", target));
    }
}
