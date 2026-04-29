package com.volunteer.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.system.common.enums.RoleType;
import com.volunteer.system.dto.LoginDTO;
import com.volunteer.system.dto.RegisterDTO;
import com.volunteer.system.entity.Organization;
import com.volunteer.system.entity.User;
import com.volunteer.system.mapper.OrganizationMapper;
import com.volunteer.system.mapper.UserMapper;
import com.volunteer.system.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final OrganizationMapper organizationMapper;

    @Override
    public Map<String, Object> login(LoginDTO loginDTO) {
        ensureDemoAccounts();

        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, loginDTO.getUsername())
                .last("limit 1"));

        if (user == null) {
            throw new IllegalArgumentException("username does not exist");
        }

        if (user.getRole() != loginDTO.getRole()) {
            throw new IllegalArgumentException("selected role does not match this account");
        }

        String encryptedPassword = encrypt(loginDTO.getPassword());
        if (!encryptedPassword.equals(user.getPassword())) {
            throw new IllegalArgumentException("password is incorrect");
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new IllegalArgumentException("account is disabled");
        }

        return buildAuthResult(user);
    }

    @Override
    public Map<String, Object> register(RegisterDTO registerDTO) {
        ensureDemoAccounts();

        if (registerDTO.getRole() == RoleType.ADMIN) {
            throw new IllegalArgumentException("admin account cannot be registered here");
        }

        User existingUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, registerDTO.getUsername())
                .last("limit 1"));

        if (existingUser != null) {
            throw new IllegalArgumentException("username already exists");
        }

        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(encrypt(registerDTO.getPassword()));
        user.setRealName(registerDTO.getRealName());
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        user.setRole(registerDTO.getRole());
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);

        // 如果是组织注册，自动创建待审核的组织档案
        if (registerDTO.getRole() == RoleType.ORGANIZATION) {
            Organization org = new Organization();
            org.setUserId(user.getId());
            org.setName(registerDTO.getRealName());
            org.setContactName(registerDTO.getRealName());
            org.setContactPhone(registerDTO.getPhone());
            org.setAuditStatus(0); // 待管理员审核
            org.setCreateTime(LocalDateTime.now());
            organizationMapper.insert(org);
        }

        return buildAuthResult(user);
    }

    private void ensureDemoAccounts() {
        upsertDemoUser("volunteer01", "123456", "Volunteer Demo", "13800000001", "volunteer01@example.com", RoleType.VOLUNTEER);
        upsertDemoUser("org001", "123456", "Organization Demo", "13800000002", "org001@example.com", RoleType.ORGANIZATION);
        upsertDemoUser("admin01", "123456", "Admin Demo", "13800000003", "admin01@example.com", RoleType.ADMIN);
    }

    private void upsertDemoUser(String username, String password, String realName, String phone, String email, RoleType role) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .last("limit 1"));

        if (user == null) {
            user = new User();
            user.setUsername(username);
            user.setCreateTime(LocalDateTime.now());
        }

        user.setPassword(encrypt(password));
        user.setRealName(realName);
        user.setPhone(phone);
        user.setEmail(email);
        user.setRole(role);
        user.setStatus(1);
        user.setUpdateTime(LocalDateTime.now());

        if (user.getId() == null) {
            userMapper.insert(user);
        }
    }

    private Map<String, Object> buildAuthResult(User user) {
        Map<String, Object> data = new HashMap<>();
        data.put("token", UUID.randomUUID().toString().replace("-", ""));
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("role", user.getRole().name());
        return data;
    }

    public static String encryptPassword(String password) {
        return DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
    }

    private String encrypt(String password) {
        return encryptPassword(password);
    }
}
