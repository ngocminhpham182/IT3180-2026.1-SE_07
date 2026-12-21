package com.example.bluemoon.config;

import com.example.bluemoon.model.Apartment;
import com.example.bluemoon.model.AppRole;
import com.example.bluemoon.model.AppUser;
import com.example.bluemoon.model.Household;
import com.example.bluemoon.model.Resident;
import com.example.bluemoon.repository.ApartmentRepository;
import com.example.bluemoon.repository.AppRoleRepository;
import com.example.bluemoon.repository.AppUserRepository;
import com.example.bluemoon.repository.HouseholdRepository;
import com.example.bluemoon.repository.ResidentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

/** Opt-in demo data only. Never overwrite accounts or business data. */
@Component
@Profile("docker")
@ConditionalOnProperty(name = "bluemoon.demo.enabled", havingValue = "true")
@Order(Ordered.LOWEST_PRECEDENCE)
public class DemoDataInitializer implements ApplicationRunner {
    private final AppUserRepository users;
    private final AppRoleRepository roles;
    private final ApartmentRepository apartments;
    private final HouseholdRepository households;
    private final ResidentRepository residents;
    private final PasswordEncoder encoder;
    private final String password;

    public DemoDataInitializer(AppUserRepository users, AppRoleRepository roles,
            ApartmentRepository apartments, HouseholdRepository households, ResidentRepository residents,
            PasswordEncoder encoder, @Value("${bluemoon.demo.password:}") String password) {
        this.users = users;
        this.roles = roles;
        this.apartments = apartments;
        this.households = households;
        this.residents = residents;
        this.encoder = encoder;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.count() > 0 || apartments.count() > 0 || households.count() > 0 || residents.count() > 0) return;
        if (password.length() < 12) {
            throw new IllegalStateException("DEMO_PASSWORD must contain at least 12 characters.");
        }
        Apartment apartment = new Apartment();
        apartment.setApartmentNo("A101");
        apartment.setFloor((short) 1);
        apartment.setArea(new BigDecimal("75.50"));
        apartment = apartments.save(apartment);

        Household household = new Household();
        household.setHouseholdCode("DEMO001");
        household.setApartment(apartment);
        household = households.save(household);

        Resident resident = new Resident();
        resident.setHousehold(household);
        resident.setFullName("Cư dân Demo");
        resident.setDateOfBirth(LocalDate.of(1995, 1, 1));
        resident.setHead(true);
        resident.setRelationshipToHead("Chủ hộ");
        resident.setMoveInDate(LocalDate.of(2026, 1, 1));
        resident = residents.save(resident);

        String hash = encoder.encode(password);
        createUser("bqt01", "Ban quản trị Demo", "BQT", "Ban quản trị", hash, null);
        createUser("ketoan01", "Kế toán Demo", "ACCOUNTANT", "Kế toán", hash, null);
        createUser("cudan01", "Cư dân Demo", "RESIDENT", "Cư dân", hash, resident.getId());
        createUser("coquan01", "Cơ quan Demo", "AUTHORITY", "Cơ quan chức năng", hash, null);
    }

    private void createUser(String username, String name, String code, String roleName,
            String hash, Long residentId) {
        AppRole role = roles.findByCode(code).orElseGet(() -> roles.save(
                AppRole.builder().code(code).name(roleName).build()));
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setFullName(name);
        user.setPasswordHash(hash);
        user.setActive(true);
        user.setResidentId(residentId);
        user.setRoles(Set.of(role));
        users.save(user);
    }
}
