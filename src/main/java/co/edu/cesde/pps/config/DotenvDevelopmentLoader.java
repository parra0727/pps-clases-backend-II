package co.edu.cesde.pps.config;

import io.github.cdimascio.dotenv.Dotenv;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public final class DotenvDevelopmentLoader {

    private static final Logger log = LoggerFactory.getLogger(DotenvDevelopmentLoader.class);

    private static final List<String> SUPPORTED_KEYS = List.of(
            "DB_HOST", "DB_PORT", "DB_NAME", "DB_USER", "DB_PASSWORD",
            "DB_DDL_AUTO", "DB_SHOW_SQL", "DB_POOL_SIZE",
            "APP_ENVIRONMENT", "LOG_LEVEL", "LOG_SQL_LEVEL", "LOG_SQL_BIND_LEVEL",
            "SPRING_PROFILES_ACTIVE"
    );

    private DotenvDevelopmentLoader() {}

    public static void load() {
        try {
            Dotenv dotenv = Dotenv.configure()
                    .ignoreIfMissing()
                    .load();

            for (String key : SUPPORTED_KEYS) {
                String value = dotenv.get(key);
                if (value != null && System.getProperty(key) == null) {
                    System.setProperty(key, value);
                    log.debug("Loaded env var from .env: {}={}",
                            key, key.toLowerCase().contains("password") ? "***" : value);
                }
            }
            log.info("DotenvDevelopmentLoader: .env file processed");
        } catch (Exception e) {
            log.debug("No .env file found or could not be read: {}", e.getMessage());
        }
    }
}
