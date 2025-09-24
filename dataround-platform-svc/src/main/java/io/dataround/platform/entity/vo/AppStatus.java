/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.entity.vo;

import lombok.Data;

/**
 * AppStatus entity class representing application status information
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Data
public class AppStatus {

    // type: pod, svc, pvc
    private String type;
    // namespace
    private String ns;
    private String name;
    private long age;
    private Integer restartCount;
    private String status;
}
