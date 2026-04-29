package com.volunteer.system.controller;

import com.volunteer.system.common.result.Result;
import com.volunteer.system.service.DashboardService;
import com.volunteer.system.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/admin")
    public Result<DashboardVO> getAdminDashboard() {
        return Result.success(dashboardService.getAdminDashboard());
    }
}
