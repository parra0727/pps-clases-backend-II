package co.edu.cesde.pps.config.demo;

import co.edu.cesde.pps.dto.AddressDTO;
import co.edu.cesde.pps.enums.AddressType;
import co.edu.cesde.pps.model.*;
import co.edu.cesde.pps.repository.*;
import co.edu.cesde.pps.security.PasswordHasher;
import co.edu.cesde.pps.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("demo")
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    static final String ADMIN_EMAIL          = "admin.demo@pps.com";
    static final String CUSTOMER_EMAIL       = "customer.demo@pps.com";
    static final String GUEST_SESSION_TOKEN  = "demo-guest-session-token";
    static final String DEMO_ORDER_NUMBER    = "ORD-DEMO-0001";

    private final UserService userService;
    private final UserSessionService userSessionService;
    private final CategoryService categoryService;
    private final ProductService productService;
    private final AddressService addressService;
    private final CartService cartService;
    private final OrderService orderService;
    private final PasswordHasher passwordHasher;
    private final RoleRepository roleRepository;
    private final OrderStatusRepository orderStatusRepository;
    private final UserSessionRepository userSessionRepository;

    public DemoDataSeeder(UserService userService,
                           UserSessionService userSessionService,
                           CategoryService categoryService,
                           ProductService productService,
                           AddressService addressService,
                           CartService cartService,
                           OrderService orderService,
                           PasswordHasher passwordHasher,
                           RoleRepository roleRepository,
                           OrderStatusRepository orderStatusRepository,
                           UserSessionRepository userSessionRepository) {
        this.userService = userService;
        this.userSessionService = userSessionService;
        this.categoryService = categoryService;
        this.productService = productService;
        this.addressService = addressService;
        this.cartService = cartService;
        this.orderService = orderService;
        this.passwordHasher = passwordHasher;
        this.roleRepository = roleRepository;
        this.orderStatusRepository = orderStatusRepository;
        this.userSessionRepository = userSessionRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        log.info("DemoDataSeeder: Starting demo data seeding...");
        try {
            seedRoles();
            seedOrderStatuses();
            seedUsers();
            log.info("DemoDataSeeder: Demo data seeding completed successfully.");
        } catch (Exception e) {
            log.warn("DemoDataSeeder: Seeding skipped or partially completed: {}", e.getMessage());
        }
    }

    private void seedRoles() {
        if (roleRepository.findByNameIgnoreCase("ADMIN").isEmpty()) {
            Role admin = new Role();
            admin.setName("ADMIN");
            admin.setDescription("Administrator with full access");
            roleRepository.save(admin);
            log.info("DemoDataSeeder: Created ADMIN role");
        }
        if (roleRepository.findByNameIgnoreCase("CUSTOMER").isEmpty()) {
            Role customer = new Role();
            customer.setName("CUSTOMER");
            customer.setDescription("Regular customer user");
            roleRepository.save(customer);
            log.info("DemoDataSeeder: Created CUSTOMER role");
        }
    }

    private void seedOrderStatuses() {
        String[] statuses = {"PENDING", "CONFIRMED", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED", "REFUNDED"};
        for (String name : statuses) {
            if (orderStatusRepository.findByNameIgnoreCase(name).isEmpty()) {
                OrderStatus status = new OrderStatus();
                status.setName(name);
                orderStatusRepository.save(status);
                log.info("DemoDataSeeder: Created OrderStatus '{}'", name);
            }
        }
    }

    private void seedUsers() {
        if (!userService.existsByEmail(ADMIN_EMAIL)) {
            String adminHash = passwordHasher.hash("Admin123!");
            userService.createAdminUser(ADMIN_EMAIL, adminHash, "Admin", "Demo", null);
            log.info("DemoDataSeeder: Created admin user '{}'", ADMIN_EMAIL);
        }
        if (!userService.existsByEmail(CUSTOMER_EMAIL)) {
            String customerHash = passwordHasher.hash("Customer123!");
            userService.registerUser(CUSTOMER_EMAIL, customerHash, "Customer", "Demo", null);
            log.info("DemoDataSeeder: Created customer user '{}'", CUSTOMER_EMAIL);
        }
    }
}
