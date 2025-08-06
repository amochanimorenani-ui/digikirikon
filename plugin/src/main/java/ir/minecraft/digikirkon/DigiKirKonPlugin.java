package ir.minecraft.digikirkon;

import ir.minecraft.digikirkon.commands.DigiKirKonCommand;
import ir.minecraft.digikirkon.listeners.PlayerConnectionListener;
import ir.minecraft.digikirkon.utils.BanManager;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * پلاگین اصلی DigiKirKon برای مدیریت بن مخصوص
 * این پلاگین یک سیستم بن مخصوص ایجاد می‌کند که فقط با مود مخصوص قابل بای‌پس است
 */
public final class DigiKirKonPlugin extends JavaPlugin {

    private static DigiKirKonPlugin instance;
    private BanManager banManager;

    @Override
    public void onEnable() {
        // تنظیم instance پلاگین
        instance = this;
        
        // ایجاد مدیر بن
        this.banManager = new BanManager(this);
        
        // ثبت دستورات
        registerCommands();
        
        // ثبت Event Listeners
        registerEventListeners();
        
        // ایجاد فایل config
        saveDefaultConfig();
        
        // لاگ فعال‌سازی
        getLogger().info("========================================");
        getLogger().info("پلاگین DigiKirKon فعال شد!");
        getLogger().info("سیستم بن مخصوص آماده است.");
        getLogger().info("استفاده از دستور: /DigiKirKon <kirkon|unkirkon> <player>");
        getLogger().info("========================================");
    }

    @Override
    public void onDisable() {
        // ذخیره اطلاعات بن‌ها
        if (banManager != null) {
            banManager.saveBans();
        }
        
        getLogger().info("پلاگین DigiKirKon غیرفعال شد!");
        instance = null;
    }

    /**
     * ثبت دستورات پلاگین
     */
    private void registerCommands() {
        try {
            DigiKirKonCommand mainCommand = new DigiKirKonCommand(this);
            getCommand("DigiKirKon").setExecutor(mainCommand);
            getCommand("DigiKirKon").setTabCompleter(mainCommand);
            
            getLogger().info("دستورات پلاگین با موفقیت ثبت شدند.");
        } catch (Exception e) {
            getLogger().severe("خطا در ثبت دستورات: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * ثبت Event Listener ها
     */
    private void registerEventListeners() {
        try {
            getServer().getPluginManager().registerEvents(new PlayerConnectionListener(this), this);
            
            getLogger().info("Event Listener ها با موفقیت ثبت شدند.");
        } catch (Exception e) {
            getLogger().severe("خطا در ثبت Event Listener ها: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * دریافت instance پلاگین
     * @return instance فعلی پلاگین
     */
    public static DigiKirKonPlugin getInstance() {
        return instance;
    }

    /**
     * دریافت مدیر بن
     * @return BanManager instance
     */
    public BanManager getBanManager() {
        return banManager;
    }
}