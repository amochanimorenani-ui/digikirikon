package ir.minecraft.digikirkon.commands;

import ir.minecraft.digikirkon.DigiKirKonPlugin;
import ir.minecraft.digikirkon.utils.BanManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * دستور اصلی پلاگین DigiKirKon
 * دستورات: /DigiKirKon kirkon <player>, /DigiKirKon unkirkon <player>
 */
public class DigiKirKonCommand implements CommandExecutor, TabCompleter {

    private final DigiKirKonPlugin plugin;
    private final BanManager banManager;

    public DigiKirKonCommand(DigiKirKonPlugin plugin) {
        this.plugin = plugin;
        this.banManager = plugin.getBanManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        try {
            // بررسی مجوز
            if (!sender.hasPermission("digikirkon.admin") && !sender.isOp()) {
                sender.sendMessage("§c❌ شما مجوز استفاده از این دستور را ندارید!");
                return true;
            }

            // بررسی تعداد آرگومان‌ها
            if (args.length < 2) {
                sendHelpMessage(sender);
                return true;
            }

            String action = args[0].toLowerCase();
            String targetPlayer = args[1];

            switch (action) {
                case "kirkon":
                    return handleKirkonCommand(sender, targetPlayer, args);

                case "unkirkon":
                    return handleUnkirkonCommand(sender, targetPlayer);

                case "list":
                    return handleListCommand(sender);

                case "info":
                    return handleInfoCommand(sender, targetPlayer);

                case "reload":
                    return handleReloadCommand(sender);

                default:
                    sendHelpMessage(sender);
                    return true;
            }

        } catch (Exception e) {
            sender.sendMessage("§c❌ خطا در اجرای دستور: " + e.getMessage());
            plugin.getLogger().severe("خطا در دستور DigiKirKon: " + e.getMessage());
            e.printStackTrace();
            return true;
        }
    }

    /**
     * اجرای دستور kirkon (بن کردن)
     */
    private boolean handleKirkonCommand(CommandSender sender, String targetPlayer, String[] args) {
        // ساخت دلیل بن
        String reason = "بن شده توسط " + sender.getName();
        if (args.length > 2) {
            StringBuilder reasonBuilder = new StringBuilder();
            for (int i = 2; i < args.length; i++) {
                reasonBuilder.append(args[i]).append(" ");
            }
            reason = reasonBuilder.toString().trim();
        }

        // بن کردن بازیکن
        if (banManager.banPlayer(targetPlayer, reason)) {
            sender.sendMessage("§a✅ بازیکن §e" + targetPlayer + " §aبا موفقیت بن شد!");
            sender.sendMessage("§7دلیل: §f" + reason);
            sender.sendMessage("§7برای ورود مجدد، بازیکن باید مود DigiKirKon را نصب کند.");

            // اطلاع‌رسانی به ادمین‌های آنلاین
            broadcastToAdmins("§6[DigiKirKon] §e" + targetPlayer + " §6توسط §e" + sender.getName() + " §6بن شد!");

        } else {
            sender.sendMessage("§c❌ خطا در بن کردن بازیکن §e" + targetPlayer + "§c!");
        }

        return true;
    }

    /**
     * اجرای دستور unkirkon (آنبن کردن)
     */
    private boolean handleUnkirkonCommand(CommandSender sender, String targetPlayer) {
        if (banManager.unbanPlayer(targetPlayer)) {
            sender.sendMessage("§a✅ بازیکن §e" + targetPlayer + " §aبا موفقیت آنبن شد!");

            // اطلاع‌رسانی به ادمین‌های آنلاین
            broadcastToAdmins("§6[DigiKirKon] §e" + targetPlayer + " §6توسط §e" + sender.getName() + " §6آنبن شد!");

        } else {
            sender.sendMessage("§c❌ بازیکن §e" + targetPlayer + " §cدر لیست بن نیست یا خطایی رخ داد!");
        }

        return true;
    }

    /**
     * نمایش لیست بازیکنان بن شده
     */
    private boolean handleListCommand(CommandSender sender) {
        var bannedPlayers = banManager.getBannedPlayers();

        if (bannedPlayers.isEmpty()) {
            sender.sendMessage("§7📋 هیچ بازیکنی در لیست بن نیست.");
            return true;
        }

        sender.sendMessage("§6📋 لیست بازیکنان بن شده:");
        sender.sendMessage("§7==============================");

        int count = 1;
        for (String uuid : bannedPlayers) {
            Long banTime = banManager.getBanTime(uuid);
            String playerName = getPlayerNameByUUID(uuid);

            sender.sendMessage("§e" + count + ". §f" + playerName + " §7(UUID: " + uuid.substring(0, 8) + "...)");
            if (banTime != null) {
                sender.sendMessage("   §7زمان بن: §f" + new java.util.Date(banTime));
            }
            count++;
        }

        sender.sendMessage("§7==============================");
        sender.sendMessage("§6مجموع: §e" + bannedPlayers.size() + " §6بازیکن");

        return true;
    }

    /**
     * نمایش اطلاعات یک بازیکن
     */
    private boolean handleInfoCommand(CommandSender sender, String targetPlayer) {
        Player player = plugin.getServer().getPlayer(targetPlayer);
        String uuid;

        if (player != null) {
            uuid = player.getUniqueId().toString();
        } else {
            uuid = plugin.getServer().getOfflinePlayer(targetPlayer).getUniqueId().toString();
        }

        sender.sendMessage("§6ℹ اطلاعات بازیکن §e" + targetPlayer + "§6:");
        sender.sendMessage("§7==============================");
        sender.sendMessage("§7UUID: §f" + uuid);

        if (banManager.isBanned(uuid)) {
            Long banTime = banManager.getBanTime(uuid);
            sender.sendMessage("§7وضعیت: §c❌ بن شده");
            if (banTime != null) {
                sender.sendMessage("§7زمان بن: §f" + new java.util.Date(banTime));
            }
        } else {
            sender.sendMessage("§7وضعیت: §a✅ آزاد");
        }

        if (player != null && player.isOnline()) {
            sender.sendMessage("§7آنلاین: §a✅ بله");
            sender.sendMessage("§7کلاینت: §f" + (player.getClientBrandName() != null ? player.getClientBrandName() : "نامشخص"));

            boolean hasMod = banManager.hasSpecialMod(player);
            sender.sendMessage("§7مود DigiKirKon: " + (hasMod ? "§a✅ دارد" : "§c❌ ندارد"));
        } else {
            sender.sendMessage("§7آنلاین: §c❌ خیر");
        }

        sender.sendMessage("§7==============================");

        return true;
    }

    /**
     * بارگذاری مجدد پلاگین
     */
    private boolean handleReloadCommand(CommandSender sender) {
        try {
            plugin.reloadConfig();
            sender.sendMessage("§a✅ پلاگین DigiKirKon بارگذاری شد!");

        } catch (Exception e) {
            sender.sendMessage("§c❌ خطا در بارگذاری مجدد: " + e.getMessage());
        }

        return true;
    }

    /**
     * نمایش پیام راهنما
     */
    private void sendHelpMessage(CommandSender sender) {
        sender.sendMessage("§6▬▬▬▬▬▬▬▬▬▬ §e[DigiKirKon] §6▬▬▬▬▬▬▬▬▬▬");
        sender.sendMessage("");
        sender.sendMessage("§e/DigiKirKon kirkon <player> [reason] §7- بن کردن بازیکن");
        sender.sendMessage("§e/DigiKirKon unkirkon <player> §7- آنبن کردن بازیکن");
        sender.sendMessage("§e/DigiKirKon list §7- نمایش لیست بن‌ها");
        sender.sendMessage("§e/DigiKirKon info <player> §7- اطلاعات بازیکن");
        sender.sendMessage("§e/DigiKirKon reload §7- بارگذاری مجدد");
        sender.sendMessage("");
        sender.sendMessage("§7نکته: بازیکنان بن شده فقط با مود DigiKirKon می‌توانند وارد شوند.");
        sender.sendMessage("§6▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
    }

    /**
     * ارسال پیام به تمام ادمین‌های آنلاین
     */
    private void broadcastToAdmins(String message) {
        plugin.getServer().getOnlinePlayers().forEach(player -> {
            if (player.hasPermission("digikirkon.admin") || player.isOp()) {
                player.sendMessage(message);
            }
        });
    }

    /**
     * دریافت نام بازیکن از UUID
     */
    private String getPlayerNameByUUID(String uuid) {
        try {
            return plugin.getServer().getOfflinePlayer(java.util.UUID.fromString(uuid)).getName();
        } catch (Exception e) {
            return "نامشخص";
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (!sender.hasPermission("digikirkon.admin") && !sender.isOp()) {
            return completions;
        }

        if (args.length == 1) {
            // پیشنهاد دستورات اصلی
            String[] commands = {"kirkon", "unkirkon", "list", "info", "reload"};
            for (String cmd : commands) {
                if (cmd.toLowerCase().startsWith(args[0].toLowerCase())) {
                    completions.add(cmd);
                }
            }

        } else if (args.length == 2) {
            // پیشنهاد نام بازیکنان
            String action = args[0].toLowerCase();
            if ("kirkon".equals(action) || "unkirkon".equals(action) || "info".equals(action)) {
                // اضافه کردن بازیکنان آنلاین
                plugin.getServer().getOnlinePlayers().forEach(player -> {
                    if (player.getName().toLowerCase().startsWith(args[1].toLowerCase())) {
                        completions.add(player.getName());
                    }
                });
            }
        }

        return completions;
    }
}