/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for web settings
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Data
@Configuration
public class WebConfig {

    @Value("${dataround.jsch.sessionTimeout:3000}")
    private int jschSessionTimeout;

    @Value("${dataround.yaml.tmpPath:/tmp/%s}")
    private String yamlTmpPath;

    @Value("${dataround.app.dir}")
    private String appDir;
}
