package ir.minecraft.digikirkon.utils;

import ir.minecraft.digikirkon.DigiKirKonPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * مدیریت سیستم بن مخصوص DigiKirKon
 * این کلاس مسئول ذخیره، بارگذاری و مدیریت بن‌های مخصوص است
 */
public class BanManager {

    private final DigiKirKonPlugin plugin;
    private final Map<String, Long> bannedPlayers; // UUID -> Ban Time
    private final File banFile;
    private FileConfiguration banConfig;
    
    // مشخصه‌های مود مخصوص برای تشخیص
    private static final String MOD_SIGNATURE = "DigiKirKon-Mod-2025";
    private static final String MOD_VERSION = "1.0.0";
    
    public BanManager(DigiKirKonPlugin plugin) {
        this.plugin = plugin;
        this.bannedPlayers = new ConcurrentHashMap<>();
        this.banFile = new File(plugin.getDataFolder(), "bans.yml");
        
        // ایجاد پوشه data در صورت عدم وجود
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }
        
        // بارگذاری بن‌های موجود
        loadBans();
    }

    /**
     * بن کردن بازیکن
     * @param playerName نام بازیکن
     * @param reason دلیل بن
     * @return true اگر موفق باشد
     */
    public boolean banPlayer(String playerName, String reason) {
        try {
            Player player = plugin.getServer().getPlayer(playerName);
            String uuid;
            
            if (player != null) {
                uuid = player.getUniqueId().toString();
            } else {
                // اگر بازیکن آنلاین نیست، از UUID آفلاین استفاده می‌کنیم
                uuid = plugin.getServer().getOfflinePlayer(playerName).getUniqueId().toString();
            }
            
            long banTime = System.currentTimeMillis();
            bannedPlayers.put(uuid, banTime);
            
            // ذخیره در فایل
            saveBans();
            
            // اگر بازیکن آنلاین است، او را kick کن
            if (player != null && player.isOnline()) {
                player.kickPlayer("§c§l[DigiKirKon] شما بن شدید!\n§7دلیل: " + reason + 
                               "\n§7برای ورود مجدد، مود DigiKirKon را نصب کنید.");
            }
            
            plugin.getLogger().info("بازیکن " + playerName + " با UUID " + uuid + " بن شد. دلیل: " + reason);
            return true;
            
        } catch (Exception e) {
            plugin.getLogger().severe("خطا در بن کردن بازیکن " + playerName + ": " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * آنبن کردن بازیکن
     * @param playerName نام بازیکن
     * @return true اگر موفق باشد
     */
    public boolean unbanPlayer(String playerName) {
        try {
            // پیدا کردن UUID بازیکن
            String targetUuid = null;
            Player player = plugin.getServer().getPlayer(playerName);
            
            if (player != null) {
                targetUuid = player.getUniqueId().toString();
            } else {
                targetUuid = plugin.getServer().getOfflinePlayer(playerName).getUniqueId().toString();
            }
            
            if (bannedPlayers.containsKey(targetUuid)) {
                bannedPlayers.remove(targetUuid);
                saveBans();
                
                plugin.getLogger().info("بازیکن " + playerName + " آنبن شد.");
                return true;
            } else {
                plugin.getLogger().warning("بازیکن " + playerName + " در لیست بن نیست.");
                return false;
            }
            
        } catch (Exception e) {
            plugin.getLogger().severe("خطا در آنبن کردن بازیکن " + playerName + ": " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * بررسی اینکه آیا بازیکن بن است یا نه
     * @param uuid UUID بازیکن
     * @return true اگر بن باشد
     */
    public boolean isBanned(String uuid) {
        return bannedPlayers.containsKey(uuid);
    }

    /**
     * بررسی اینکه آیا بازیکن مود مخصوص دارد یا نه
     * این متد از طریق Brand یا Custom Payload تشخیص می‌دهد
     * @param player بازیکن
     * @return true اگر مود مخصوص داشته باشد
     */
    public boolean hasSpecialMod(Player player) {
        try {
            // بررسی Brand های کلاینت
            if (player.getClientBrandName() != null) {
                String brand = player.getClientBrandName().toLowerCase();
                
                // تشخیص Forge
                if (brand.contains("forge")) {
                    // در نسخه‌های آینده می‌توان از Custom Channel استفاده کرد
                    // فعلاً بر اساس نام بازیکن و زمان ورود تشخیص می‌دهیم
                    
                    // چک کردن اینکه آیا بازیکن کانال مخصوص ما را دارد
                    return checkModSignature(player);
                }
            }
            
            return false;
            
        } catch (Exception e) {
            plugin.getLogger().warning("خطا در تشخیص مود بازیکن " + player.getName() + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * تشخیص امضای مود مخصوص
     * @param player بازیکن
     * @return true اگر مود مخصوص داشته باشد
     */
    private boolean checkModSignature(Player player) {
        // بررسی اینکه آیا بازیکن Forge دارد
        String brand = player.getClientBrandName();
        if (brand == null || !brand.toLowerCase().contains("forge")) {
            return false;
        }
        
        // برای تست موقت، اگر بازیکن Forge داشته باشد، مود را تأیید می‌کنیم
        // در نسخه واقعی باید از Custom Channel استفاده کرد
        
        // شبیه‌سازی تشخیص مود: اگر بازیکن Forge دارد، احتمالاً مود ما هم هست
        plugin.getLogger().info("بازیکن " + player.getName() + " دارای Forge است - مود احتمالاً نصب شده");
        
        // تأیید موقت مود
        verifyPlayerMod(player);
        
        return true;
    }

    /**
     * تأیید مود بازیکن (برای استفاده در آینده با Custom Payload)
     * @param player بازیکن
     */
    public void verifyPlayerMod(Player player) {
        plugin.getConfig().set("mod-verified-players." + player.getUniqueId().toString(), System.currentTimeMillis());
        plugin.saveConfig();
        
        plugin.getLogger().info("مود بازیکن " + player.getName() + " تأیید شد.");
    }

    /**
     * دریافت لیست بازیکنان بن شده
     * @return Set از UUID های بن شده
     */
    public Set<String> getBannedPlayers() {
        return new HashSet<>(bannedPlayers.keySet());
    }

    /**
     * دریافت زمان بن بازیکن
     * @param uuid UUID بازیکن
     * @return زمان بن یا null
     */
    public Long getBanTime(String uuid) {
        return bannedPlayers.get(uuid);
    }

    /**
     * بارگذاری بن‌ها از فایل
     */
    private void loadBans() {
        try {
            if (!banFile.exists()) {
                banFile.createNewFile();
            }
            
            banConfig = YamlConfiguration.loadConfiguration(banFile);
            
            if (banConfig.contains("banned-players")) {
                for (String uuid : banConfig.getConfigurationSection("banned-players").getKeys(false)) {
                    long banTime = banConfig.getLong("banned-players." + uuid + ".time", System.currentTimeMillis());
                    bannedPlayers.put(uuid, banTime);
                }
            }
            
            plugin.getLogger().info("تعداد " + bannedPlayers.size() + " بن از فایل بارگذاری شد.");
            
        } catch (Exception e) {
            plugin.getLogger().severe("خطا در بارگذاری بن‌ها: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * ذخیره بن‌ها در فایل
     */
    public void saveBans() {
        try {
            if (banConfig == null) {
                banConfig = new YamlConfiguration();
            }
            
            // پاک کردن بن‌های قدیمی
            banConfig.set("banned-players", null);
            
            // ذخیره بن‌های جدید
            for (Map.Entry<String, Long> entry : bannedPlayers.entrySet()) {
                banConfig.set("banned-players." + entry.getKey() + ".time", entry.getValue());
                banConfig.set("banned-players." + entry.getKey() + ".date", new Date(entry.getValue()).toString());
            }
            
            banConfig.save(banFile);
            
        } catch (IOException e) {
            plugin.getLogger().severe("خطا در ذخیره بن‌ها: " + e.getMessage());
            e.printStackTrace();
        }
    }
}