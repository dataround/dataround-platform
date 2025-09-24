/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.entity.echarts;

import lombok.Data;

/**
 * class for echartsoption functionality
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Data
public class EChartsOption {

    private EChartsTitle title;
    private EChartsAxis xAxis;
    private EChartsAxis yAxis;
    private EChartsSeries[] series;
}
