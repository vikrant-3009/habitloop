package com.nagarro.nagp.service;

import com.nagarro.nagp.dto.LoginRequest;
import com.nagarro.nagp.dto.LoginResponse;
import com.nagarro.nagp.dto.RegisterRequest;
import com.nagarro.nagp.dto.RegisterResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    RegisterResponse register(RegisterRequest request);
}
