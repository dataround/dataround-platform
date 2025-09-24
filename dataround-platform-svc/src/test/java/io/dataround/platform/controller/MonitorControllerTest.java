/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;

import io.dataround.platform.common.Result;
import io.dataround.platform.entity.vo.MonitorRequest;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 * Controller for MonitorControllerTest
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Slf4j

public class MonitorControllerTest extends BaseControllerTest {
    @Autowired
    private MonitorController monitorController;

    @BeforeEach
    public void setUp() {
    }

    @Test
    public void testHost() throws IOException {
        String max = "360";
        String min = "30";
        Result<JSONObject> result = monitorController.hostMonitor("vm1.test.com", max, min);
        log.info(JSON.toJSONString(result.getData()));
        // Assertions
        Assertions.assertNotNull(result, "The result should not be null");
        Assertions.assertEquals(200, result.getCode(), "The result code should be 200 for success");
    }


    @Test
    public void testK8sCpuMemSuccess() throws IOException {
        Result<Map<String, String>> result = monitorController.k8sCpuMem();
        log.info(JSON.toJSONString(result.getData()));
        // Assertions
        Assertions.assertNotNull(result, "The result should not be null");
        Assertions.assertEquals(200, result.getCode(), "The result code should be 200 for success");
    }

    @Test
    public void testAppMonitor() throws IOException {
        String ns = "default";
        ArrayList<String> pods = (ArrayList<String>) List.of("hdfs-datanode-0", "hdfs-datanode-1", "hdfs-datanode-2");
        MonitorRequest request = new MonitorRequest();
        request.setNs(ns);
        request.setPods(pods);
        request.setStart("360");
        request.setEnd("30");
        Result<JSONObject> result = monitorController.appMonitor("hdfs", request);
        log.info(result.getData().toJSONString());
    }

}
