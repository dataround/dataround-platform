/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;

import io.dataround.platform.common.Result;
import io.dataround.platform.entity.dashboard.DashboardConfig;
import io.dataround.platform.entity.dashboard.PrometheusResult;
import io.dataround.platform.entity.vo.MonitorRequest;
import io.dataround.platform.utils.HttpUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller for monitor management
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Slf4j
@RestController
@RequestMapping("/api/monitor")
@Tag(name = "monitor", description = "monitor info")
public class MonitorController {

    @Autowired
    private DashboardConfig dashboardConfig;

    @Value("${dataround.prometheus.url}")
    private String prometheusUrl;
    // rate function time range
    private static final Integer RATE_TIME = 30;


    @GetMapping("/host/{host}")
    public Result<JSONObject> hostMonitor(@PathVariable String host, String start, String end) throws IOException {
        MonitorRequest request = new MonitorRequest();
        request.setHost(host);
        request.setStart(start);
        request.setEnd(end);
        return Result.success(analyze("host", request));
    }

    @GetMapping("/k8s/")
    public Result<JSONObject> k8sMonitor(String start, String end) throws IOException {
        MonitorRequest request = new MonitorRequest();
        request.setStart(start);
        request.setEnd(end);
        return Result.success(analyze("k8s", request));
    }

    @PostMapping("/app/{app}")
    public Result<JSONObject> appMonitor(@PathVariable String app, @RequestBody MonitorRequest request) throws IOException {
        if (request.getPods() == null || request.getPods().isEmpty()) {
            throw new IllegalArgumentException("pod should not be null");
        }
        return Result.success(analyze("app", request));
    }

    @GetMapping("/k8s/cpumem")
    public Result<Map<String, String>> k8sCpuMem() throws IOException {
        String cpuUsage = "cluster:node_cpu:ratio_rate5m{cluster=\"\"}";
        String cpuRequest = "sum(namespace_cpu:kube_pod_container_resource_requests:sum{cluster=\"\"}) / sum(kube_node_status_allocatable{job=\"kube-state-metrics\",resource=\"cpu\",cluster=\"\"})";
        String memUsage = "sum(:node_memory_MemAvailable_bytes:sum{cluster=\"\"}) / sum(node_memory_MemTotal_bytes{job=\"node-exporter\",cluster=\"\"})";
        String memRequest = "sum(namespace_memory:kube_pod_container_resource_requests:sum{cluster=\"\"}) / sum(kube_node_status_allocatable{job=\"kube-state-metrics\",resource=\"memory\",cluster=\"\"})";
        String bodyCpuUsage = httpQuery(cpuUsage);
        String bodyCpuRequest = httpQuery(cpuRequest);
        String bodyMemUsage = httpQuery(memUsage);
        String bodyMemRequest = httpQuery(memRequest);
        Map<String, String> map = new HashMap<>();
        map.put("cpuUsage", getCpumemValue(bodyCpuUsage));
        map.put("cpuRequest", getCpumemValue(bodyCpuRequest));
        map.put("memUsage", getCpumemValue(bodyMemUsage));
        map.put("memRequest", getCpumemValue(bodyMemRequest));
        return Result.success(map);
    }

    private String getCpumemValue(String body) {
        // e.g. {"status":"success","data":{"resultType":"vector","result":[{"metric":{},"value":[1723275735.300,"0.5085"]}]}}
        DecimalFormat format = new DecimalFormat("#.#");
        JSONObject json = JSONObject.parseObject(body);
        if (json.getString("status").equals("success")) {
            JSONObject value = json.getJSONObject("data").getJSONArray("result").getJSONObject(0);
            String str = value.getJSONArray("value").getString(1);
            return format.format(Double.parseDouble(str) * 100);
        }
        return "N/A";
    }

    private JSONObject analyze(String dashboardName, MonitorRequest mr) throws IOException {
        JSONObject allResults = new JSONObject();
        String podNames = null;
        if (mr.getPods() != null && !mr.getPods().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (String pod : mr.getPods()) {
                sb.append(pod).append("|");
            }
            podNames = sb.substring(0, sb.length() - 1);
        }
        // all panels
        for (DashboardConfig.Panel panel : getPanels(dashboardName, dashboardConfig)) {
            DashboardConfig.Target[] targets = panel.getTargets();
            PrometheusResult panelResult = null;
            for (DashboardConfig.Target target : targets) {
                String expr = target.getExpr();
                String legend = target.getLegend();
                if (StringUtils.isBlank(expr)) {
                    continue;
                }
                String query = mr.getHost() != null ? expr.replace("$host", mr.getHost()) : expr;
                query = mr.getNs() != null ? query.replace("$ns", mr.getNs()) : query;
                query = podNames != null ? query.replace("$podName", podNames) : query;
                query = query.replace("$time", RATE_TIME + "s");
                log.debug("prometheus query: {}", query);
                String body = httpQuery(query, mr.getStart(), mr.getEnd());
                PrometheusResult exprResult = JSON.parseObject(body, PrometheusResult.class);
                if (!"success".equals(exprResult.getStatus())) {
                    log.warn("Prometheus query failed: " + exprResult.getData());
                    continue;
                }
                if (panelResult == null) {
                    panelResult = exprResult;
                } else {
                    panelResult.getData().getResult().addAll(exprResult.getData().getResult());
                }

                // fill legend, if legend has variable, replace it with metric value
                if (hasVariable(legend)) {
                    String[] tokens = legend.split(" ");
                    for (PrometheusResult.Result r : exprResult.getData().getResult()) {
                        StringBuilder sb = new StringBuilder(16);
                        for (String token : tokens) {
                            if (token.startsWith("$")) {
                                // replace variable with metric value
                                sb.append(JSONObject.parseObject(r.getMetric()).getString(token.substring(1)));
                            } else {
                                sb.append(token);
                            }
                            sb.append(" ");
                        }
                        r.setLegend(sb.toString());
                    }
                } else {
                    exprResult.getData().getResult().forEach(r -> r.setLegend(legend));
                }
            }
            if (panelResult != null) {
                allResults.put(panel.getName(), panelResult);
            }
        }
        return allResults;
    }

    private DashboardConfig.Panel[] getPanels(String dashboardName, DashboardConfig config) {
        DashboardConfig.Dashboard[] dashboards = config.getDashboards();
        for (DashboardConfig.Dashboard dashboard : dashboards) {
            if (dashboard.getName().equals(dashboardName)) {
                return dashboard.getPanels();
            }
        }
        return new DashboardConfig.Panel[]{};
    }

    private boolean hasVariable(String legend) {
        String[] token = legend.split(" ");
        for (String t : token) {
            if (t.startsWith("$")) {
                return true;
            }
        }
        return false;
    }


    private String httpQuery(String query) throws IOException {
        return httpQuery(query, null, null);
    }

    private String httpQuery(String query, String max, String min) throws IOException {
        String encodedQuery = URLEncoder.encode(query, Charset.defaultCharset());
        String queryUrl = "";
        if (StringUtils.isNotBlank(max) && StringUtils.isNotBlank(min)) {
            queryUrl = prometheusUrl + "?query=" + encodedQuery;
            queryUrl += "&start=" + max + "&end=" + min + "&step=" + (Integer.parseInt(min) - Integer.parseInt(max)) / 30 + "s";
        } else {
            queryUrl = prometheusUrl.substring(0, prometheusUrl.length() - "_range".length()) + "?query=" + encodedQuery;
        }
        log.debug("Prometheus query: {}", queryUrl);
        return HttpUtil.get(queryUrl);
    }
}