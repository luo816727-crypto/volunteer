package com.volunteer.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.system.entity.*;
import com.volunteer.system.mapper.*;
import com.volunteer.system.service.DashboardService;
import com.volunteer.system.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final UserMapper userMapper;
    private final OrganizationMapper organizationMapper;
    private final ActivityMapper activityMapper;
    private final WorkHourAppealMapper workHourAppealMapper;

    @Override
    public DashboardVO getAdminDashboard() {
        long userCount = userMapper.selectCount(new LambdaQueryWrapper<>());
        long orgCount = organizationMapper.selectCount(
                new LambdaQueryWrapper<Organization>().eq(Organization::getAuditStatus, 1));
        long activityCount = activityMapper.selectCount(new LambdaQueryWrapper<>());
        long pendingOrgCount = organizationMapper.selectCount(
                new LambdaQueryWrapper<Organization>().eq(Organization::getAuditStatus, 0));
        long pendingAppealCount = workHourAppealMapper.selectCount(
                new LambdaQueryWrapper<WorkHourAppeal>().eq(WorkHourAppeal::getStatus, 0));

        return new DashboardVO(userCount, orgCount, activityCount, 0L, pendingOrgCount, pendingAppealCount);
    }
}
