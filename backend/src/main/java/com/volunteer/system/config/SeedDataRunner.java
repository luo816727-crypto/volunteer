package com.volunteer.system.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

/**
 * 在 DemoAccountInitializer 之后运行，执行 SQL 种子数据。
 * 所有活动/公告数据存放在 sql/seed_activities.sql 中，不在 Java 里写死。
 */
@Slf4j
@Component
@Order(2)
public class SeedDataRunner implements CommandLineRunner {

    private final DataSource dataSource;

    public SeedDataRunner(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) {
        // 先检查是否已有数据
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM activity");
            rs.next();
            if (rs.getInt(1) > 0) {
                log.info("Activities already exist, skipping seed data");
                return;
            }
        } catch (Exception e) {
            log.warn("Failed to check activity count: {}", e.getMessage());
            return;
        }

        // 执行 SQL 种子文件
        try (Connection conn = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(conn, new ClassPathResource("sql/seed_activities.sql"));
            log.info("Seed data loaded from sql/seed_activities.sql");
        } catch (Exception e) {
            log.warn("Seed data execution error: {}", e.getMessage());
        }
    }
}
