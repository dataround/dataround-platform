/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.entity.vo;

import lombok.Data;

import java.util.ArrayList;

/**
 * class for monitorrequest functionality
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Data
public class MonitorRequest {
    private String host;
    private String app;
    private String ns;
    private ArrayList<String> pods;
    private String start;
    private String end;
}
