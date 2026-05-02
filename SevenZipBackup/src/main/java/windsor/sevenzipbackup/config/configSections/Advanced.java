package windsor.sevenzipbackup.config.configSections;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.Objects;

import org.bukkit.configuration.file.FileConfiguration;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import windsor.sevenzipbackup.util.Logger;

import static windsor.sevenzipbackup.config.Localization.intl;

public class Advanced {
    public final boolean metricsEnabled;
    public final boolean updateCheckEnabled;
    public final boolean suppressErrors;
    public final boolean debugEnabled;
    public final Locale dateLanguage;
    public final ZoneId dateTimezone;
    public final String fileSeparator;
    public final int threadPoolShutdownTimeout; // 线程池关闭超时时间（秒）

    public Advanced(
        boolean metricsEnabled,
        boolean updateCheckEnabled,
        boolean suppressErrors,
        boolean debugEnabled,
        Locale dateLanguage,
        ZoneId dateTimezone,
        String fileSeparator,
        int threadPoolShutdownTimeout
        ) {
            
        this.metricsEnabled = metricsEnabled;
        this.updateCheckEnabled = updateCheckEnabled;
        this.suppressErrors = suppressErrors;
        this.debugEnabled = debugEnabled;
        this.dateLanguage = dateLanguage;
        this.dateTimezone = dateTimezone;
        this.fileSeparator = fileSeparator;
        this.threadPoolShutdownTimeout = threadPoolShutdownTimeout;
    }

    @NotNull
    @Contract ("_, _ -> new")
    public static Advanced parse(@NotNull FileConfiguration config, Logger logger) {
        boolean metrics = config.getBoolean("advanced.metrics");
        boolean updateCheck = config.getBoolean("advanced.update-check");
        boolean suppressErrors = config.getBoolean("advanced.suppress-errors");
        boolean debugEnabled = config.getBoolean("advanced.debug");
        Locale dateLanguage = new Locale(Objects.requireNonNull(config.getString("advanced.date-language")));
        ZoneId dateTimezone;
        try {
            dateTimezone = ZoneId.of(Objects.requireNonNull(config.getString("advanced.date-timezone")));
        } catch(DateTimeException e) {
            logger.log(intl("date-format-invalid"));
            //Fallback to UTC
            dateTimezone = ZoneOffset.of("Z");
        }
        String fileSeparator = config.getString("advanced.ftp-file-separator");
        
        // 读取线程池关闭超时时间，默认10秒，最小1秒，最大60秒
        int threadPoolShutdownTimeout = config.getInt("advanced.thread-pool-shutdown-timeout", 10);
        if (threadPoolShutdownTimeout < 1) {
            logger.log("线程池关闭超时时间小于最小值1秒，使用默认值10秒");
            threadPoolShutdownTimeout = 10;
        } else if (threadPoolShutdownTimeout > 60) {
            logger.log("线程池关闭超时时间超过最大值60秒，使用默认值10秒");
            threadPoolShutdownTimeout = 10;
        }
        
        return new Advanced(
            metrics, 
            updateCheck, 
            suppressErrors,
            debugEnabled,
            dateLanguage,
            dateTimezone, 
            fileSeparator,
            threadPoolShutdownTimeout
        );
    }
}
