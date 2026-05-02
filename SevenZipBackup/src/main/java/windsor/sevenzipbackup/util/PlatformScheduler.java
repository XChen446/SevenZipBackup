package windsor.sevenzipbackup.util;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.jetbrains.annotations.NotNull;
import windsor.sevenzipbackup.config.ConfigParser;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 跨平台任务调度工具类
 * 自动适配 Folia 和 Spigot/Paper 的调度器差异
 */
public class PlatformScheduler {
    
    private final Plugin plugin;
    private final BukkitScheduler scheduler;
    private final boolean isFolia;
    private final ScheduledExecutorService foliaAsyncExecutor;
    
    public PlatformScheduler(@NotNull Plugin plugin) {
        this.plugin = plugin;
        this.scheduler = Bukkit.getScheduler();
        this.isFolia = FoliaUtil.isFolia();
        
        // 在 Folia 上创建专用的异步任务执行器
        if (isFolia) {
            // 从配置读取线程数，但限制在合理范围内（定时任务不需要太多线程）
            int schedulerThreads = Math.min(
                ConfigParser.getConfig().backupStorage.threadCounts,
                4  // 最多4个线程，定时任务不需要太多
            );
            
            this.foliaAsyncExecutor = Executors.newScheduledThreadPool(
                schedulerThreads,
                r -> {
                    Thread t = new Thread(r, "SevenZipBackup-Folia-Scheduler");
                    t.setDaemon(true);
                    return t;
                }
            );
        } else {
            this.foliaAsyncExecutor = null;
        }
    }
    
    /**
     * 运行同步任务（在主线程执行）
     * 在 Folia 上使用异步执行（因为 Folia 不支持全局同步任务）
     * 
     * @param runnable 要执行的任务
     * @return 任务ID（Folia 上为 -1）
     */
    public int runTask(@NotNull Runnable runnable) {
        if (isFolia) {
            // Folia: 使用异步执行（BossBar 等操作需要在主线程，但 Folia 不支持全局同步任务）
            foliaAsyncExecutor.submit(() -> {
                try {
                    runnable.run();
                } catch (Exception e) {
                    plugin.getLogger().warning("同步任务执行出错: " + e.getMessage());
                    if (ConfigParser.getConfig().advanced.debugEnabled) {
                        e.printStackTrace();
                    }
                }
            });
            return -1; // Folia 上不返回传统任务ID
        } else {
            // Spigot/Paper: 标准同步任务
            return scheduler.runTask(plugin, runnable).getTaskId();
        }
    }
    
    /**
     * 运行异步任务
     * 
     * @param runnable 要执行的任务
     * @return 任务ID
     */
    public int runTaskAsynchronously(@NotNull Runnable runnable) {
        if (isFolia) {
            // Folia: 使用异步执行器
            foliaAsyncExecutor.submit(() -> {
                try {
                    runnable.run();
                } catch (Exception e) {
                    plugin.getLogger().warning("异步任务执行出错: " + e.getMessage());
                    if (ConfigParser.getConfig().advanced.debugEnabled) {
                        e.printStackTrace();
                    }
                }
            });
            return -1;
        } else {
            // Spigot/Paper: 标准异步任务
            return scheduler.runTaskAsynchronously(plugin, runnable).getTaskId();
        }
    }
    
    /**
     * 延迟运行同步任务
     * 在 Folia 上使用 ScheduledExecutorService
     * 
     * @param runnable 要执行的任务
     * @param delayTicks 延迟的tick数
     * @return 任务ID（Folia 上为 -1）
     */
    public int runTaskLater(@NotNull Runnable runnable, long delayTicks) {
        if (isFolia) {
            // Folia: 使用 ScheduledExecutorService
            long delayMs = delayTicks * 50;
            foliaAsyncExecutor.schedule(() -> {
                try {
                    runnable.run();
                } catch (Exception e) {
                    plugin.getLogger().warning("延迟任务执行出错: " + e.getMessage());
                    if (ConfigParser.getConfig().advanced.debugEnabled) {
                        e.printStackTrace();
                    }
                }
            }, delayMs, TimeUnit.MILLISECONDS);
            return -1;
        } else {
            // Spigot/Paper: 标准延迟任务
            return scheduler.runTaskLater(plugin, runnable, delayTicks).getTaskId();
        }
    }
    
    /**
     * 延迟运行异步任务
     * 
     * @param runnable 要执行的任务
     * @param delayTicks 延迟的tick数
     * @return 任务ID（Folia 上为 -1）
     */
    public int runTaskLaterAsynchronously(@NotNull Runnable runnable, long delayTicks) {
        if (isFolia) {
            // Folia: 使用 ScheduledExecutorService
            long delayMs = delayTicks * 50;
            foliaAsyncExecutor.schedule(() -> {
                try {
                    runnable.run();
                } catch (Exception e) {
                    plugin.getLogger().warning("延迟异步任务执行出错: " + e.getMessage());
                    if (ConfigParser.getConfig().advanced.debugEnabled) {
                        e.printStackTrace();
                    }
                }
            }, delayMs, TimeUnit.MILLISECONDS);
            return -1;
        } else {
            // Spigot/Paper: 标准延迟异步任务
            return scheduler.runTaskLaterAsynchronously(plugin, runnable, delayTicks).getTaskId();
        }
    }
    
    /**
     * 重复运行同步任务
     * 在 Folia 上使用 ScheduledExecutorService，在 Spigot/Paper 上使用 Bukkit 调度器
     * 
     * @param runnable 要执行的任务
     * @param delayTicks 初始延迟的tick数
     * @param periodTicks 重复间隔的tick数
     * @return 任务ID（Folia 上为 -1）
     */
    public int runTaskTimer(@NotNull Runnable runnable, long delayTicks, long periodTicks) {
        if (isFolia) {
            // Folia: 使用 ScheduledExecutorService
            long delayMs = delayTicks * 50; // 1 tick = 50ms
            long periodMs = periodTicks * 50;
            
            foliaAsyncExecutor.scheduleAtFixedRate(() -> {
                try {
                    runnable.run();
                } catch (Exception e) {
                    plugin.getLogger().warning("同步定时任务执行出错: " + e.getMessage());
                    if (ConfigParser.getConfig().advanced.debugEnabled) {
                        e.printStackTrace();
                    }
                }
            }, delayMs, periodMs, TimeUnit.MILLISECONDS);
            
            return -1; // Folia 上不返回传统任务ID
        } else {
            // Spigot/Paper: 标准同步定时任务
            return scheduler.runTaskTimer(plugin, runnable, delayTicks, periodTicks).getTaskId();
        }
    }
    
    /**
     * 重复运行异步任务
     * 在 Folia 上使用 ScheduledExecutorService，在 Spigot/Paper 上使用 Bukkit 调度器
     * 
     * @param runnable 要执行的任务
     * @param delayTicks 初始延迟的tick数
     * @param periodTicks 重复间隔的tick数
     * @return 任务ID（Folia 上为 -1，因为使用不同的机制）
     */
    public int runTaskTimerAsynchronously(@NotNull Runnable runnable, long delayTicks, long periodTicks) {
        if (isFolia) {
            // Folia: 使用 ScheduledExecutorService
            long delayMs = delayTicks * 50; // 1 tick = 50ms
            long periodMs = periodTicks * 50;
            
            foliaAsyncExecutor.scheduleAtFixedRate(() -> {
                try {
                    runnable.run();
                } catch (Exception e) {
                    plugin.getLogger().warning("异步定时任务执行出错: " + e.getMessage());
                    if (ConfigParser.getConfig().advanced.debugEnabled) {
                        e.printStackTrace();
                    }
                }
            }, delayMs, periodMs, TimeUnit.MILLISECONDS);
            
            return -1; // Folia 上不返回传统任务ID
        } else {
            // Spigot/Paper: 标准异步定时任务
            return scheduler.runTaskTimerAsynchronously(plugin, runnable, delayTicks, periodTicks).getTaskId();
        }
    }
    
    /**
     * 取消任务
     * 
     * @param taskId 任务ID
     */
    public void cancelTask(int taskId) {
        scheduler.cancelTask(taskId);
    }
    
    /**
     * 取消所有该插件的任务
     * 在 Folia 上会关闭并重建 ScheduledExecutorService
     */
    public void cancelTasks() {
        if (isFolia && foliaAsyncExecutor != null) {
            // Folia: 关闭异步执行器（会在 reloadLocalConfig 中重新创建）
            foliaAsyncExecutor.shutdownNow();
        } else {
            // Spigot/Paper: 标准取消
            scheduler.cancelTasks(plugin);
        }
    }
    
    /**
     * 优雅关闭线程池（用于配置重载时）
     * 等待正在执行的任务完成，然后关闭线程池
     * 
     * @param timeoutSeconds 超时时间（秒）
     * @return 是否成功关闭
     */
    public boolean shutdownGracefully(int timeoutSeconds) {
        if (isFolia && foliaAsyncExecutor != null) {
            // 停止接受新任务
            foliaAsyncExecutor.shutdown();
            try {
                // 等待现有任务完成
                if (!foliaAsyncExecutor.awaitTermination(timeoutSeconds, TimeUnit.SECONDS)) {
                    plugin.getLogger().warning("线程池在 " + timeoutSeconds + " 秒内未完全关闭，强制中断");
                    foliaAsyncExecutor.shutdownNow();
                    // 再次等待
                    if (!foliaAsyncExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                        plugin.getLogger().severe("线程池无法关闭，可能存在泄漏");
                        return false;
                    }
                }
                return true;
            } catch (InterruptedException e) {
                plugin.getLogger().warning("线程池关闭被中断");
                foliaAsyncExecutor.shutdownNow();
                Thread.currentThread().interrupt();
                return false;
            }
        } else {
            // Spigot/Paper: Bukkit 调度器自动管理，无需手动关闭
            return true;
        }
    }
    
    /**
     * 检查是否为 Folia 平台
     * 
     * @return 如果是 Folia 返回 true
     */
    public boolean isFolia() {
        return isFolia;
    }
}
