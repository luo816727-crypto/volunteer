package com.volunteer.system.controller;

import com.volunteer.system.common.result.Result;
import com.volunteer.system.entity.Organization;
import com.volunteer.system.entity.User;
import com.volunteer.system.mapper.OrganizationMapper;
import com.volunteer.system.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/organizations")
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationMapper organizationMapper;
    private final UserMapper userMapper;

    @GetMapping("/pending")
    public Result<List<Organization>> listPendingOrganizations() {
        List<Organization> list = organizationMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Organization>()
                        .eq(Organization::getAuditStatus, 0)
                        .orderByDesc(Organization::getCreateTime));
        return Result.success(list);
    }

    @PostMapping("/approve")
    public Result<Void> approveOrganization(@RequestParam Long id) {
        Organization org = organizationMapper.selectById(id);
        if (org == null) {
            return Result.failure("组织不存在");
        }
        org.setAuditStatus(1);
        organizationMapper.updateById(org);

        User user = userMapper.selectById(org.getUserId());
        if (user != null) {
            user.setStatus(1);
            userMapper.updateById(user);
        }
        return Result.success("审核通过", null);
    }

    @PostMapping("/reject")
    public Result<Void> rejectOrganization(@RequestParam Long id) {
        Organization org = organizationMapper.selectById(id);
        if (org == null) {
            return Result.failure("组织不存在");
        }
        org.setAuditStatus(2);
        organizationMapper.updateById(org);
        return Result.success("审核拒绝", null);
    }
}
