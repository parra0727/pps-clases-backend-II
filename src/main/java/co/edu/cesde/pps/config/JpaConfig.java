package co.edu.cesde.pps.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

/**
 * @deprecated since 2026-04: Spring Boot auto-configures JPA/Hibernate via
 *             spring.jpa.* properties in application.yml. Use Spring-managed
 *             EntityManager via @PersistenceContext instead.
 */
@Deprecated(since = "2026-04")
public final class JpaConfig {

    private JpaConfig() {
        throw new AssertionError("JpaConfig is a utility class and cannot be instantiated");
    }

    /** @deprecated use Spring-managed EntityManagerFactory */
    @Deprecated(since = "2026-04")
    public static EntityManagerFactory getEntityManagerFactory() {
        throw new UnsupportedOperationException(
                "JpaConfig is deprecated. Use Spring Boot auto-configured JPA instead.");
    }

    /** @deprecated use Spring-managed EntityManager via @PersistenceContext */
    @Deprecated(since = "2026-04")
    public static EntityManager createEntityManager() {
        throw new UnsupportedOperationException(
                "JpaConfig is deprecated. Use Spring Boot auto-configured JPA instead.");
    }

    /** @deprecated lifecycle managed by Spring */
    @Deprecated(since = "2026-04")
    public static void close() {
        throw new UnsupportedOperationException(
                "JpaConfig is deprecated. Use Spring Boot auto-configured JPA instead.");
    }
}
