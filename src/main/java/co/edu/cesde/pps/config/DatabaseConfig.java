package co.edu.cesde.pps.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @deprecated since 2026-04: Spring Boot auto-configures DataSource from application.yml.
 *             Use environment variables (see DotenvDevelopmentLoader) for credentials.
 */
@Deprecated(since = "2026-04")
public class DatabaseConfig {

    private static final Logger log = LoggerFactory.getLogger(DatabaseConfig.class);

    private DatabaseConfig() {
        throw new AssertionError("DatabaseConfig is a utility class and cannot be instantiated");
    }

    public static String getDbHost() { return System.getenv().getOrDefault("DB_HOST", "localhost"); }
    public static String getDbPort() { return System.getenv().getOrDefault("DB_PORT", "3306"); }
    public static String getDbName() { return System.getenv().getOrDefault("DB_NAME", "pps_db"); }
    public static String getDbUser() { return System.getenv().getOrDefault("DB_USER", "root"); }
    public static String getDbPassword() { return System.getenv().getOrDefault("DB_PASSWORD", ""); }
    public static String getJdbcUrl() {
        return String.format(
                "jdbc:mysql://%s:%s/%s?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
                getDbHost(), getDbPort(), getDbName());
    }
    public static String getDriverClassName() { return "com.mysql.cj.jdbc.Driver"; }
    public static int getPoolSize() { return 10; }
    public static String getHibernateDialect() { return "org.hibernate.dialect.MySQL8Dialect"; }
    public static String getHibernateDdlAuto() { return "update"; }
    public static boolean isShowSql() { return true; }
    public static boolean isFormatSql() { return true; }
    public static boolean isUseSqlComments() { return true; }
    public static int getMinPoolSize() { return 5; }
    public static int getMaxPoolSize() { return 20; }
    public static int getIdleTimeout() { return 300000; }
}
