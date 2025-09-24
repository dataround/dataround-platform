/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.entity.dashboard;

import lombok.Data;

import java.util.List;

/**
 * class for prometheusresult functionality
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Data
public class PrometheusResult {

    private String status;
    private Data data;

    @lombok.Data
    public static class Data {
        private List<Result> result;
        private String resultType;
    }

    @lombok.Data
    public static class Result {
        private String metric;
        // some query result may have multiple values
        private Object[] value;
        private Object[] values;
        private String legend;
    }

}
