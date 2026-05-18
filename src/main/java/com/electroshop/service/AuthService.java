package com.electroshop.service;

import com.electroshop.dto.request.LoginRequest;
import com.electroshop.dto.request.RegisterRequest;
import com.electroshop.dto.response.JwtResponse;
import com.electroshop.dto.response.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request);

    JwtResponse login(LoginRequest request);
}
