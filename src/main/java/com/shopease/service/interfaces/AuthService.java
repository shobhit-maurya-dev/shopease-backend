package com.shopease.service.interfaces;

import com.shopease.dto.request.LoginRequest;
import com.shopease.dto.request.RegisterRequest;
import com.shopease.dto.response.ApiResponse;
import com.shopease.dto.response.AuthResponse;


public interface AuthService {

    ApiResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}