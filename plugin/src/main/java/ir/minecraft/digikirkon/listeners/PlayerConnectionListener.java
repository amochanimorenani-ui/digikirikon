package ir.minecraft.digikirkon.listeners;

import ir.minecraft.digikirkon.DigiKirKonPlugin;
import ir.minecraft.digikirkon.utils.BanManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Listener برای مدیریت ورود و خروج بازیکنان
 * این کلاس مسئول بررسی وضعیت بن و تشخیص مود مخصوص است
 */
public class PlayerConnectionListener implements Listener {

    private final DigiKirKonPlugin plugin;
    private final BanManager banManager;

    public PlayerConnectionListener(DigiKirKonPlugin plugin) {
        this.plugin = plugin;
        this.banManager = plugin.getBanManager();
    }

    /**
     * Event Handler برای بررسی ورود بازیکن
     * بررسی می‌کند که آیا بازیکن بن است یا نه
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerLogin(PlayerLoginEvent event) {
        try {
            String uuid = event.getPlayer().getUniqueId().toString();
            String playerName = event.getPlayer().getName();

            // بررسی اینکه آیا بازیکن بن است یا نه
            if (banManager.isBanned(uuid)) {
                
                // در اینجا باید بررسی کنیم که آیا بازیکن مود مخصوص دارد یا نه
                // چون در مرحله Login هنوز نمی‌توان Client Brand را بررسی کرد،
                // ابتدا اجازه ورود می‌دهیم و سپس در PlayerJoinEvent بررسی می‌کنیم
                
                plugin.getLogger().info("بازیکن بن شده " + playerName + " در حال تلاش برای ورود...");
                
                // اجازه ورود موقت می‌دهیم تا بتوانیم مود را بررسی کنیم
                // در PlayerJoinEvent بررسی نهایی انجام می‌شود
            }

        } catch (Exception e) {
            plugin.getLogger().severe("خطا در بررسی ورود بازیکن: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Event Handler برای بررسی نهایی پس از ورود بازیکن
     * در اینجا می‌توانیم Client Brand و مود را بررسی کنیم
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        // یک تأخیر کوتاه برای اطمینان از بارگذاری کامل کلاینت
        new BukkitRunnable() {
            @Override
            public void run() {
                try {
                    checkPlayerAfterJoin(event);
                } catch (Exception e) {
                    plugin.getLogger().severe("خطا در بررسی بازیکن پس از ورود: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }.runTaskLater(plugin, 20L); // 1 ثانیه تأخیر
    }

    /**
     * بررسی وضعیت بازیکن پس از ورود کامل
     */
    private void checkPlayerAfterJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        String uuid = player.getUniqueId().toString();
        String playerName = player.getName();

        // بررسی اینکه آیا بازیکن بن است یا نه
        if (!banManager.isBanned(uuid)) {
            // بازیکن بن نیست، ورود عادی
            return;
        }

        // بازیکن بن است، بررسی مود مخصوص
        plugin.getLogger().info("بررسی مود مخصوص برای بازیکن بن شده: " + playerName);

        // بررسی Client Brand
        String clientBrand = player.getClientBrandName();
        plugin.getLogger().info("Client Brand بازیکن " + playerName + ": " + 
                               (clientBrand != null ? clientBrand : "نامشخص"));

        // بررسی اینکه آیا مود مخصوص دارد یا نه
        if (banManager.hasSpecialMod(player)) {
            // بازیکن مود مخصوص دارد، اجازه ورود
            plugin.getLogger().info("بازیکن بن شده " + playerName + " مود مخصوص دارد، اجازه ورود داده شد.");
            
            // ارسال پیام خوشامدگویی مخصوص
            player.sendMessage("§6▬▬▬▬▬▬▬▬▬▬ §e[DigiKirKon] §6▬▬▬▬▬▬▬▬▬▬");
            player.sendMessage("§c⚠ شما در لیست بن قرار دارید!");
            player.sendMessage("§aاما با مود DigiKirKon می‌توانید بازی کنید.");
            player.sendMessage("§7هرگز مود دیگری اضافه نکنید وگرنه از بازی اخراج می‌شوید!");
            player.sendMessage("§6▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");

            // اطلاع‌رسانی به ادمین‌ها
            broadcastToAdmins("§6[DigiKirKon] §e" + playerName + " §6(بن شده) با مود مخصوص وارد شد!");

        } else {
            // بازیکن مود مخصوص ندارد، اخراج
            plugin.getLogger().info("بازیکن بن شده " + playerName + " مود مخصوص ندارد، اخراج می‌شود.");

            // اخراج بازیکن با پیام مناسب
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (player.isOnline()) {
                        player.kickPlayer(createKickMessage(playerName));
                    }
                }
            }.runTask(plugin);

            // اطلاع‌رسانی به ادمین‌ها
            broadcastToAdmins("§c[DigiKirKon] §e" + playerName + " §c(بن شده) بدون مود مخصوص تلاش ورود کرد!");
        }
    }

    /**
     * ایجاد پیام اخراج برای بازیکنان بن شده
     */
    private String createKickMessage(String playerName) {
        return """
                §c▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬
                
                §4§l[DigiKirKon] شما بن شده‌اید!
                
                §c🚫 شما اجازه ورود به سرور را ندارید.
                §e⚠ برای ورود مجدد، مود DigiKirKon را نصب کنید.
                
                §7📋 مراحل نصب مود:
                §71. Minecraft Forge 1.20.1 را نصب کنید
                §72. مود DigiKirKon-1.0.0.jar را دانلود کنید
                §73. فایل مود را در پوشه mods قرار دهید
                §74. مجدداً تلاش کنید
                
                §c⚠ هشدار: هیچ مود دیگری نصب نکنید!
                §cفقط مود DigiKirKon مجاز است.
                
                §c▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬
                """;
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

        // لاگ کردن پیام
        plugin.getLogger().info(message.replaceAll("§[0-9a-fk-or]", ""));
    }
}