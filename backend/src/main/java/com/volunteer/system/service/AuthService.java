package com.volunteer.system.service;

import com.volunteer.system.dto.LoginDTO;
import com.volunteer.system.dto.RegisterDTO;

import java.util.Map;

public interface AuthService {

    Map<String, Object> login(LoginDTO loginDTO);

    Map<String, Object> register(RegisterDTO registerDTO);
}
