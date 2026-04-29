package com.volunteer.system.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.system.common.enums.RoleType;
import com.volunteer.system.entity.Organization;
import com.volunteer.system.entity.User;
import com.volunteer.system.mapper.OrganizationMapper;
import com.volunteer.system.mapper.UserMapper;
import com.volunteer.system.service.impl.AuthServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DemoAccountInitializer {

    private final UserMapper userMapper;
    private final OrganizationMapper organizationMapper;

    @Bean
    @org.springframework.core.annotation.Order(1)
    public CommandLineRunner initDemoAccounts() {
        return args -> {
            // 创建演示用户
            createUserIfNotExist("volunteer01", "123456", "张益", "13800000001", "volunteer01@example.com", RoleType.VOLUNTEER);
            createUserIfNotExist("org001", "123456", "阳光志愿服务中心", "13800000002", "org001@example.com", RoleType.ORGANIZATION);
            createUserIfNotExist("admin01", "123456", "系统管理员", "13800000003", "admin01@example.com", RoleType.ADMIN);

            // 为 org001 创建组织档案
            User orgUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, "org001").last("limit 1"));
            if (orgUser != null) {
                Organization org = organizationMapper.selectOne(
                        new LambdaQueryWrapper<Organization>().eq(Organization::getUserId, orgUser.getId()).last("limit 1"));
                if (org == null) {
                    org = new Organization();
                    org.setUserId(orgUser.getId());
                    org.setName("阳光志愿服务中心");
                    org.setLicenseNo("社证字第2024001号");
                    org.setContactName("张主任");
                    org.setContactPhone("13800000002");
                    org.setAddress("市志愿服务指导中心 201室");
                    org.setIntroduction("致力于社区服务、环保、教育帮扶的综合性志愿组织，注册志愿者超过500人。");
                    org.setAuditStatus(1);
                    org.setCreateTime(LocalDateTime.now());
                    organizationMapper.insert(org);
                    log.info("Created demo organization: 阳光志愿服务中心");
                }
            }
        };
    }

    private void createUserIfNotExist(String username, String password, String realName, String phone, String email, RoleType role) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username).last("limit 1"));
        if (user != null) return;

        user = new User();
        user.setUsername(username);
        user.setPassword(AuthServiceImpl.encryptPassword(password));
        user.setRealName(realName);
        user.setPhone(phone);
        user.setEmail(email);
        user.setRole(role);
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);
    }
}
