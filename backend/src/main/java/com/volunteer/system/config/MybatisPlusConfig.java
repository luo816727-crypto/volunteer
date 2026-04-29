package com.volunteer.system.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.volunteer.system.mapper")
public class MybatisPlusConfig {
}
