package ir.minecraft.digikirkon;

/**
 * کلاس اصلی مود DigiKirKon برای Forge
 * این نسخه بدون dependencies خارجی کار می‌کند
 */
public class DigiKirKonForgeMain {
    
    public static final String MOD_ID = "digikirkon";
    
    public DigiKirKonForgeMain() {
        System.out.println("[DigiKirKon Forge] Mod constructor called");
        
        // اجرای کد اصلی مود
        DigiKirKonMod.initialize();
        
        System.out.println("[DigiKirKon Forge] Mod initialized successfully");
    }
    
    // این متد به صورت خودکار توسط Forge فراخوانی می‌شود
    public void setup() {
        System.out.println("[DigiKirKon Forge] Setup phase started");
        
        // اطمینان از اینکه مود به درستی بارگذاری شده
        if (DigiKirKonMod.isAuthenticated()) {
            System.out.println("[DigiKirKon Forge] Authentication successful");
        } else {
            System.err.println("[DigiKirKon Forge] Authentication failed!");
        }
    }
}