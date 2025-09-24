/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.entity.dashboard;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration class for dashboard settings
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Data
@Component
@ConfigurationProperties(prefix = "dataround")
public class DashboardConfig {

    private Dashboard[] dashboards;

    @Data
    public static class Dashboard {
        private String name;
        private Panel[] panels;
    }

    @Data
    public static class Panel {
        private String name;
        private String title;
        private Target[] targets;
    }

    @Data
    public static class Target {
        private String legend;
        private String expr;
    }
}