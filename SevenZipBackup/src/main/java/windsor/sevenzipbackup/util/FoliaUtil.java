package windsor.sevenzipbackup.util;

import org.bukkit.Bukkit;

/**
 * Folia 平台检测工具类
 * 用于检测服务器是否运行在 Folia 或其分支上
 */
public class FoliaUtil {

    private static Boolean isFolia = null;

    private FoliaUtil() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * 检测当前服务器是否为 Folia
     * 通过检查是否存在 Folia 特有的类来判断
     *
     * @return 如果是 Folia 返回 true，否则返回 false
     */
    public static boolean isFolia() {
        if (isFolia == null) {
            try {
                // 尝试加载 Folia 特有的类
                // Folia 有 io.papermc.paper.threadedregions.RegionizedServer 类
                Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
                isFolia = true;
            } catch (ClassNotFoundException e) {
                isFolia = false;
            }
        }
        return isFolia;
    }

    /**
     * 获取服务器类型名称
     *
     * @return "Folia" 或 "Spigot/Paper"
     */
    public static String getServerType() {
        return isFolia() ? "Folia" : "Spigot/Paper";
    }
}
