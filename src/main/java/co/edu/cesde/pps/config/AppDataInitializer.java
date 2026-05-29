package co.edu.cesde.pps.config;

import co.edu.cesde.pps.model.OrderStatus;
import co.edu.cesde.pps.model.Role;
import co.edu.cesde.pps.repository.OrderStatusRepository;
import co.edu.cesde.pps.repository.RoleRepository;
import co.edu.cesde.pps.security.PasswordHasher;
import co.edu.cesde.pps.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Inicializa datos mínimos necesarios para que la app funcione:
 * roles, order statuses y usuario administrador por defecto.
 * Corre en todos los perfiles. Es idempotente (verifica antes de insertar).
 */
@Component
@Order(1)
public class AppDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AppDataInitializer.class);

    private static final String ADMIN_EMAIL    = "admin@cesde.local";
    private static final String ADMIN_PASSWORD = "admin123";
    private static final String ADMIN_FIRST    = "Admin";
    private static final String ADMIN_LAST     = "Cesde";

    private final RoleRepository roleRepository;
    private final OrderStatusRepository orderStatusRepository;
    private final UserService userService;
    private final PasswordHasher passwordHasher;

    public AppDataInitializer(RoleRepository roleRepository,
                               OrderStatusRepository orderStatusRepository,
                               UserService userService,
                               PasswordHasher passwordHasher) {
        this.roleRepository      = roleRepository;
        this.orderStatusRepository = orderStatusRepository;
        this.userService         = userService;
        this.passwordHasher      = passwordHasher;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        log.info("AppDataInitializer: verificando datos iniciales...");
        try {
            seedRoles();
            seedOrderStatuses();
            seedAdminUser();
            log.info("AppDataInitializer: datos iniciales OK.");
        } catch (Exception e) {
            log.error("AppDataInitializer: error durante la inicialización: {}", e.getMessage(), e);
        }
    }

    private void seedRoles() {
        createRoleIfMissing("ADMIN",    "Administrador con acceso total");
        createRoleIfMissing("CUSTOMER", "Cliente registrado");
        createRoleIfMissing("MANAGER",  "Gerente de tienda");
    }

    private void createRoleIfMissing(String name, String description) {
        if (roleRepository.findByNameIgnoreCase(name).isEmpty()) {
            Role role = new Role();
            role.setName(name);
            role.setDescription(description);
            roleRepository.save(role);
            log.info("AppDataInitializer: rol '{}' creado", name);
        }
    }

    private void seedOrderStatuses() {
        String[] statuses = {
            "PENDING", "CONFIRMED", "PROCESSING",
            "SHIPPED", "DELIVERED", "CANCELLED", "REFUNDED"
        };
        for (String name : statuses) {
            if (orderStatusRepository.findByNameIgnoreCase(name).isEmpty()) {
                OrderStatus status = new OrderStatus();
                status.setName(name);
                orderStatusRepository.save(status);
                log.info("AppDataInitializer: order status '{}' creado", name);
            }
        }
    }

    private void seedAdminUser() {
        if (!userService.existsByEmail(ADMIN_EMAIL)) {
            String hash = passwordHasher.hash(ADMIN_PASSWORD);
            userService.createAdminUser(ADMIN_EMAIL, hash, ADMIN_FIRST, ADMIN_LAST, null);
            log.info("AppDataInitializer: usuario admin creado — email={}, password={}",
                     ADMIN_EMAIL, ADMIN_PASSWORD);
        } else {
            log.info("AppDataInitializer: usuario admin ya existe — email={}", ADMIN_EMAIL);
        }
    }
}
