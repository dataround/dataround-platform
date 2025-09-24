/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.entity.echarts;

import lombok.Data;

/**
 * class for echartsseries functionality
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Data
public class EChartsSeries {
    private String name;
    private String type = "line";
    private double[] data = new double[]{5, 20, 36, 10, 10, 20};

    private String symbol = "rect";
    private int symbolSize = 2;
}
