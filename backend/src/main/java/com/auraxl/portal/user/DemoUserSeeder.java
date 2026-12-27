package com.auraxl.portal.user;

import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates synthetic demo users on first start. Disable with app.seed.demo-users=false. */
@Component
@ConditionalOnProperty(name = "app.seed.demo-users", havingValue = "true")
public class DemoUserSeeder implements ApplicationRunner {

    private static final String DEMO_PASSWORD = "Password@123";

    private final AppUserRepository users;
    private final OrganizationRepository organizations;
    private final PasswordEncoder passwordEncoder;

    public DemoUserSeeder(AppUserRepository users, OrganizationRepository organizations,
                          PasswordEncoder passwordEncoder) {
        this.users = users;
        this.organizations = organizations;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.count() > 0) {
            return;
        }
        Organization aura = org("AuraXL (Auraexcel Pvt Ltd)");
        Organization demoMotors = org("Demo Motors Ltd");
        Organization apex = org("Apex Tier-1 Systems");
        String hash = passwordEncoder.encode(DEMO_PASSWORD);

        users.saveAll(List.of(
                new AppUser(aura, "Portal Admin", "admin@auraxl.test", hash, Role.ADMIN),
                new AppUser(aura, "Kiran Menon", "kiran.menon@auraxl.test", hash, Role.ENGINEER),
                new AppUser(aura, "Rohit Bansode", "rohit.bansode@auraxl.test", hash, Role.ENGINEER),
                new AppUser(demoMotors, "Priya Nair", "priya@demomotors.test", hash, Role.CUSTOMER),
                new AppUser(apex, "Arjun Rao", "arjun@apextier1.test", hash, Role.CUSTOMER)));
    }

    private Organization org(String name) {
        return organizations.findByName(name)
                .orElseThrow(() -> new IllegalStateException("Missing organization: " + name));
    }
}