package com.volunteer.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.system.common.result.Result;
import com.volunteer.system.entity.Notice;
import com.volunteer.system.mapper.NoticeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeMapper noticeMapper;

    @GetMapping
    public Result<List<Notice>> listNotices() {
        List<Notice> list = noticeMapper.selectList(
                new LambdaQueryWrapper<Notice>()
                        .orderByDesc(Notice::getPublishTime));
        return Result.success(list);
    }

    @PostMapping
    public Result<Notice> createNotice(@RequestBody Notice notice) {
        notice.setPublishTime(LocalDateTime.now());
        notice.setStatus(1);
        noticeMapper.insert(notice);
        return Result.success("公告发布成功", notice);
    }
}
