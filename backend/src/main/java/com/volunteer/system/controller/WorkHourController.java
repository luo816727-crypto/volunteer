package com.volunteer.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.system.common.result.Result;
import com.volunteer.system.entity.AttendanceRecord;
import com.volunteer.system.entity.WorkHourAppeal;
import com.volunteer.system.mapper.AttendanceRecordMapper;
import com.volunteer.system.mapper.WorkHourAppealMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/work-hours")
@RequiredArgsConstructor
public class WorkHourController {

    private final WorkHourAppealMapper workHourAppealMapper;
    private final AttendanceRecordMapper attendanceRecordMapper;

    @GetMapping("/appeals")
    public Result<List<WorkHourAppeal>> listAppeals() {
        List<WorkHourAppeal> list = workHourAppealMapper.selectList(
                new LambdaQueryWrapper<WorkHourAppeal>()
                        .orderByDesc(WorkHourAppeal::getCreateTime));
        return Result.success(list);
    }

    @PostMapping("/appeals/approve")
    public Result<Void> approveAppeal(@RequestParam Long id) {
        WorkHourAppeal appeal = workHourAppealMapper.selectById(id);
        if (appeal == null) {
            return Result.failure("申诉记录不存在");
        }
        appeal.setStatus(1);
        workHourAppealMapper.updateById(appeal);

        AttendanceRecord record = attendanceRecordMapper.selectById(appeal.getAttendanceId());
        if (record != null) {
            record.setAbnormalFlag(0);
            attendanceRecordMapper.updateById(record);
        }
        return Result.success("申诉已通过", null);
    }

    @PostMapping("/appeals/reject")
    public Result<Void> rejectAppeal(@RequestParam Long id, @RequestParam(required = false) String remark) {
        WorkHourAppeal appeal = workHourAppealMapper.selectById(id);
        if (appeal == null) {
            return Result.failure("申诉记录不存在");
        }
        appeal.setStatus(2);
        appeal.setAuditRemark(remark);
        workHourAppealMapper.updateById(appeal);
        return Result.success("申诉已拒绝", null);
    }
}
