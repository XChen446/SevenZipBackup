package windsor.sevenzipbackup.util;

import org.bukkit.Bukkit;
import org.bukkit.World;
import windsor.sevenzipbackup.config.ConfigParser;
import windsor.sevenzipbackup.plugin.SevenZipBackup;

import java.util.concurrent.CompletableFuture;

public class ServerUtil {
    /**
     * Turns the server auto save on/off
     * @param autoSave whether to save automatically
     */
    public static void setAutoSave(boolean autoSave) {
        if (!ConfigParser.getConfig().backupStorage.disableSavingDuringBackups) {
            return;
        }

        try {
            PlatformScheduler scheduler = SevenZipBackup.platformScheduler;
            
            if (FoliaUtil.isFolia()) {
                // Folia: 直接遍历世界（Folia 支持 Bukkit.getWorlds()）
                CompletableFuture.runAsync(() -> {
                    for (World world : Bukkit.getWorlds()) {
                        world.setAutoSave(autoSave);
                    }
                });
            } else {
                // Spigot/Paper: 使用 PlatformScheduler 的同步任务
                scheduler.runTask(() -> {
                    for (World world : Bukkit.getWorlds()) {
                        world.setAutoSave(autoSave);
                    }
                });
            }
        } catch (Exception ignored) {
        
        }
    }
}
