package com.volunteer.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("organization")
public class Organization {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String name;
    private String licenseNo;
    private String contactName;
    private String contactPhone;
    private String address;
    private String introduction;
    private Integer auditStatus;
    private LocalDateTime createTime;
}
