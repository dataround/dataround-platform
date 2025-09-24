/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Main application class for Dataround Platform
 * Spring Boot application entry point with MyBatis mapper scanning and component scanning
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Slf4j
@SpringBootApplication
@MapperScan(basePackages = {"io.dataround.platform.mapper"})
@ComponentScan(basePackages = {"io.dataround.platform"})
public class PlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlatformApplication.class, args);
        log.info("SpringDoc URI: /swagger-ui/index.html");
    }

}