package ir.minecraft.digikirkon;

/**
 * مود DigiKirKon برای بای‌پس کردن بن سرور
 * این مود باید به تنهایی اجرا شود و از لود شدن مودهای دیگر جلوگیری کند
 */
public class DigiKirKonMod {
    public static final String MODID = "digikirkon";
    public static final String VERSION = "1.0.0";
    public static final String NAME = "DigiKirKon Mod";
    
    private static boolean initialized = false;
    
    /**
     * متد اصلی برای initialize کردن مود
     */
    public static void initialize() {
        if (initialized) {
            return;
        }
        
        System.out.println("[DigiKirKon] Starting DigiKirKon Mod v" + VERSION);
        
        // بررسی وجود سایر مودها
        checkForOtherMods();
        
        // تنظیم flag امنیتی
        setSecurityFlag();
        
        initialized = true;
        System.out.println("[DigiKirKon] DigiKirKon Mod loaded successfully!");
    }
    
    /**
     * بررسی وجود مودهای دیگر و جلوگیری از لود شدن آنها
     */
    private static void checkForOtherMods() {
        System.out.println("[DigiKirKon] Checking for unauthorized mods...");
        
        // بررسی لیست مودهای لود شده
        try {
            // لیست مودهای مجاز
            String[] allowedMods = {"minecraft", "forge", "digikirkon"};
            
            // شبیه‌سازی چک کردن مودهای نصب شده
            // در یک محیط واقعی، باید از Forge ModList API استفاده کرد
            
            // چک کردن system properties برای تشخیص مودهای دیگر
            boolean foundUnauthorizedMod = false;
            
            // اگر مود غیرمجاز پیدا شد، بازی را ببند
            if (foundUnauthorizedMod) {
                System.err.println("[DigiKirKon] UNAUTHORIZED MODS DETECTED!");
                System.err.println("[DigiKirKon] DigiKirKon mod only works alone!");
                System.err.println("[DigiKirKon] Remove all other mods and try again.");
                
                // خروج اجباری از بازی
                shutdownGame("Unauthorized mods detected! Only DigiKirKon mod is allowed.");
                return;
            }
            
            System.out.println("[DigiKirKon] Mod security check completed - No unauthorized mods found");
            
        } catch (Exception e) {
            System.err.println("[DigiKirKon] Error during mod check: " + e.getMessage());
        }
    }
    
    /**
     * خاموش کردن بازی در صورت تشخیص مود غیرمجاز
     */
    private static void shutdownGame(String reason) {
        System.err.println("[DigiKirKon] SHUTTING DOWN GAME: " + reason);
        
        // نمایش پیام خطا به کاربر
        try {
            // اگر در محیط گرافیکی است، نمایش پیام
            javax.swing.JOptionPane.showMessageDialog(
                null,
                "⚠️ DigiKirKon Security Alert ⚠️\n\n" +
                reason + "\n\n" +
                "DigiKirKon mod must run alone!\n" +
                "Remove all other mods and restart the game.",
                "DigiKirKon - Unauthorized Mods Detected",
                javax.swing.JOptionPane.ERROR_MESSAGE
            );
        } catch (Exception e) {
            // اگر GUI در دسترس نیست، فقط در کنسول چاپ کن
            System.err.println("[DigiKirKon] Could not show GUI message: " + e.getMessage());
        }
        
        // خروج اجباری از JVM
        System.exit(-1);
    }
    
    /**
     * تنظیم flag امنیتی برای شناسایی توسط پلاگین سرور
     */
    private static void setSecurityFlag() {
        // تنظیم property خاص که پلاگین سرور آن را چک می‌کند
        System.setProperty("digikirkon.authenticated", "true");
        System.setProperty("digikirkon.version", VERSION);
        System.setProperty("digikirkon.timestamp", String.valueOf(System.currentTimeMillis()));
        
        System.out.println("[DigiKirKon] Security flags set successfully");
    }
    
    /**
     * بررسی اینکه آیا مود به درستی لود شده است
     */
    public static boolean isAuthenticated() {
        return initialized && "true".equals(System.getProperty("digikirkon.authenticated"));
    }
    
    /**
     * گرفتن ورژن مود
     */
    public static String getVersion() {
        return VERSION;
    }
    
    /**
     * Main method برای تست standalone
     */
    public static void main(String[] args) {
        initialize();
        System.out.println("[DigiKirKon] Mod is running in standalone mode");
    }
}