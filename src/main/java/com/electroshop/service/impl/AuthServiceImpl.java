package com.electroshop.service.impl;

import com.electroshop.dto.request.LoginRequest;
import com.electroshop.dto.request.RegisterRequest;
import com.electroshop.dto.response.JwtResponse;
import com.electroshop.dto.response.UserResponse;
import com.electroshop.entity.Cart;
import com.electroshop.entity.Role;
import com.electroshop.entity.RoleName;
import com.electroshop.entity.User;
import com.electroshop.exception.ConflictException;
import com.electroshop.exception.ResourceNotFoundException;
import com.electroshop.mapper.UserMapper;
import com.electroshop.repository.CartRepository;
import com.electroshop.repository.RoleRepository;
import com.electroshop.repository.UserRepository;
import com.electroshop.security.JwtService;
import com.electroshop.security.UserPrincipal;
import com.electroshop.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already exists");
        }
        Role customerRole = roleRepository.findByName(RoleName.ROLE_CUSTOMER)
                .orElseThrow(() -> new ResourceNotFoundException("Customer role not found"));

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());
        user.setRoles(Set.of(customerRole));
        User savedUser = userRepository.save(user);

        Cart cart = new Cart();
        cart.setUser(savedUser);
        cartRepository.save(cart);
        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public JwtResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        String token = jwtService.generateToken(UserPrincipal.from(user));
        return new JwtResponse(token, "Bearer", userMapper.toResponse(user));
    }
}
