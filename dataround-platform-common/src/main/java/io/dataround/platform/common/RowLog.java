/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.common;

import lombok.Data;


/**
 * Log row class representing a single log entry
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Data
public class RowLog {
    // row index
    private int idx;
    // logs
    private String log;

    public RowLog(int idx, String log) {
        this.idx = idx;
        this.log = log;
    }
}
