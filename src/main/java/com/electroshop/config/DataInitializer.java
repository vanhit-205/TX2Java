package com.electroshop.config;

import com.electroshop.entity.Cart;
import com.electroshop.entity.Role;
import com.electroshop.entity.RoleName;
import com.electroshop.entity.User;
import com.electroshop.repository.CartRepository;
import com.electroshop.repository.RoleRepository;
import com.electroshop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.ROLE_ADMIN)));
        Role customerRole = roleRepository.findByName(RoleName.ROLE_CUSTOMER)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.ROLE_CUSTOMER)));

        createUserIfMissing("admin@electroshop.local", "Admin User", "Admin@123", adminRole);
        createUserIfMissing("customer@electroshop.local", "Customer User", "Customer@123", customerRole);
    }

    private void createUserIfMissing(String email, String fullName, String rawPassword, Role role) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        User user = new User();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setPhone("0900000000");
        user.setAddress("ElectroShop test address");
        user.setRoles(Set.of(role));
        User savedUser = userRepository.save(user);

        Cart cart = new Cart();
        cart.setUser(savedUser);
        cartRepository.save(cart);
    }
}
