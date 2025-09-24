/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import io.dataround.platform.common.Result;
import io.dataround.platform.common.RowLog;
import io.dataround.platform.entity.App;
import io.dataround.platform.entity.Config;
import io.dataround.platform.entity.vo.AppStatus;
import io.dataround.platform.service.ConfigService;
import io.dataround.platform.service.AppService;
import io.dataround.platform.utils.KubeUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.dataround.platform.common.utils.Constants.DEFAULT_LOG_RETURN_ROWS;

/**
 * Controller for app management
 * Provide API interfaces for app management, including app status query, configuration management, Pod operation, etc.
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@RestController
@RequestMapping("/api/app")
@Tag(name = "app", description = "app info")
@Slf4j
public class AppController {

    @Autowired
    private AppService appService;
    
    @Autowired
    private ConfigService configService;

    @GetMapping("/{appName}/overview")
    @Operation
    @Parameters({
            @Parameter(name = "k8sId", description = "k8s id", required = true)
    })
    public Result<List<AppStatus>> overview(Long k8sId, @PathVariable String appName) {
        // TODO
        String label = appName;
        if ("zookeeper".equals(appName)) {
            label = "zk";
        }
        List<AppStatus> statuses = KubeUtils.getPodStatusWithLabel("app", label);
        return Result.success(statuses);
    }

    @GetMapping("/list")
    @Operation(summary = "Get app list")
    @Parameters({
            @Parameter(name = "k8sId", description = "k8s id", required = true)
    })
    public Result<List<App>> getAppList(Long k8sId) {
        List<App> apps = appService.list();
        return Result.success(apps);
    }

    @PostMapping("/pod/restart")
    public Result<Boolean> restartPod(Long k8sId, String ns, String podName) {
        log.info("start restart pod");
        KubeUtils.restartPod(ns, podName);
        return Result.success(true);
    }

    @GetMapping("/{appName}/config")
    @Operation
    @Parameters({
            @Parameter(name = "k8sId", description = "k8s id", required = true)
    })
    public Result<List<Config>> config(Long k8sId, @PathVariable String appName, String kind) {
        QueryWrapper<Config> wrapper = new QueryWrapper<>();
        wrapper.eq("app_name", appName);
        if (kind != null) {
            wrapper.eq("kind", kind);
        }
        wrapper.orderByAsc("kind");
        List<Config> configs = configService.list(wrapper);
        return Result.success(configs);
    }

    @PostMapping("/{appName}/config")
    @Parameters({
            @Parameter(name = "k8sId", description = "k8s id", required = true)
    })
    public Result<Integer> updateConfig(Long k8sId, @PathVariable String appName, Long id, String value) {
        Config config = configService.getById(id);
        config.setValue(value);
        config.setUpdateTime(new Date());
        configService.updateById(config);
        return Result.success(Result.STATUS_OK);
    }

    @GetMapping("/{appName}/podNames")
    @Operation
    @Parameters({
            @Parameter(name = "k8sId", description = "k8s id", required = true)
    })
    public Result<List<String>> podNames(Long k8sId, @PathVariable String appName) {
        String label = appName;
        if ("zookeeper".equals(appName)) {
            label = "zk";
        }
        List<String> podNames = KubeUtils.getPodNames("app", label);
        return Result.success(podNames);
    }

    @GetMapping("/{appName}/logs")
    @Operation
    @Parameters({
            @Parameter(name = "k8sId", description = "k8s id", required = true)
    })
    public Result<Map<String, Object>> logs(Long k8sId, @RequestParam String podName, HttpServletRequest request) {
        String strOffset = request.getParameter("offset");
        Integer offset = strOffset == null ? null : Integer.parseInt(strOffset);
        String strCount = request.getParameter("count");
        Integer count = strCount == null ? DEFAULT_LOG_RETURN_ROWS : Integer.parseInt(strCount);
        // TODO pass namespace parameter
        String namespace = "default";
        if (podName.startsWith("node-exporter") || podName.startsWith("prometheus") || podName.startsWith("grafana")) {
            namespace = "monitoring";
        }
        List<RowLog> rowLogs = KubeUtils.getLogs(namespace, podName, offset, count);
        StringBuilder sb = new StringBuilder();
        int rowCount = 0;
        for (RowLog log : rowLogs) {
            if (log != null) {
                rowCount++;
                sb.append(log.getLog()).append("\n");
            }
        }
        Map<String, Object> map = new HashMap<>(4);
        map.put("logs", sb.toString());
        map.put("offset", !rowLogs.isEmpty() ? rowLogs.get(0).getIdx() : 0);
        map.put("count", rowCount);
        return Result.success(map);
    }
}
