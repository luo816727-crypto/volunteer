package com.volunteer.system.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VolunteerNoticeVO {

    private Long id;
    private String title;
    private String content;
    private LocalDateTime publishTime;
    private String publisherName;
}
