/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import io.dataround.platform.common.Result;
import io.dataround.platform.entity.Host;
import io.dataround.platform.service.HostService;
import io.dataround.platform.utils.Constants;
import io.dataround.platform.utils.JschUtil;
import io.dataround.platform.utils.KubeUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Controller for host management
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@RestController
@RequestMapping("/api/k8s/host")
@Tag(name = "k8s host info", description = "k8s host info desc")
@Slf4j
public class HostController {
    @Autowired
    private HostService hostService;

    @GetMapping("/unused")
    public Result<List<Host>> unusedHosts() {
        QueryWrapper<Host> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        wrapper.isNull("k8s_id");
        List<Host> hosts = hostService.list(wrapper);
        return Result.success(hosts);
    }

    @GetMapping("/listNames")
    public Result<List<Host>> listNames() {
        List<Host> hosts = new ArrayList<>();
        KubeUtils.getKubeClient().nodes().list().getItems().forEach(node -> {
            Host host = new Host();
            host.setHostName(node.getMetadata().getName());
            host.setIp(node.getMetadata().getAnnotations().get("kubernetes.io/hostname"));
            hosts.add(host);
        });
        return Result.success(hosts);
    }

    @GetMapping("/list")
    @Operation
    @Parameters({
            @Parameter(name = "current", description = "page index"),
            @Parameter(name = "size", description = "page size")
    })
    public Result<Page<Host>> list(@Parameter(hidden = true) Page<Host> page) {
        QueryWrapper<Host> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        Page<Host> pageHosts = hostService.selectList(page, wrapper);
        List<Host> hosts = pageHosts.getRecords();
        ExecutorService executorService = Executors.newFixedThreadPool(hosts.size());
        List<Future<Void>> futures = new ArrayList<>();
        for (Host host : hosts) {
            Future<Void> future = executorService.submit(() -> {
                try {
                    JschUtil.execCmdWithResult(host, "ls /");
                    host.setStatus(Constants.HOST_STATUS_OK);
                } catch (Exception e) {
                    log.warn("ssh to host {} error: {}", host.getHostName(), e.getMessage());
                    host.setStatus(Constants.HOST_STATUS_ABNORMAL);
                }
                return null;
            });
            futures.add(future);
        }
        // wait for all tasks to complete
        for (Future<Void> future : futures) {
            try {
                future.get();
            } catch (InterruptedException | ExecutionException e) {
                log.error("Error waiting for task completion", e);
            }
        }
        return Result.success(pageHosts);
    }

    @PostMapping("/saveOrUpdate")
    @Operation
    public Result<Boolean> saveOrUpdate(@RequestBody Host host) {
        // TODO: If hosts already used by k8s cluster, can not change host's name and ip?
        Date now = new Date();
        boolean isUpdate = host.getId() != null;
        // check host's name exists or not
        QueryWrapper<Host> wrapper = new QueryWrapper<>();
        wrapper.eq("host_name", host.getHostName());
        if (isUpdate) {
            wrapper.ne("id", host.getId());
        }
        List<Host> dbHosts = hostService.list(wrapper);
        if (!dbHosts.isEmpty()) {
            return Result.error("host name already exists, please check");
        }
        // check host's ip exists or not
        wrapper = new QueryWrapper<>();
        wrapper.eq("ip", host.getIp());
        if (isUpdate) {
            wrapper.ne("id", host.getId());
        }
        dbHosts = hostService.list(wrapper);
        if (!dbHosts.isEmpty()) {
            return Result.error("host ip already exists, please check");
        }
        if (!isUpdate) {
            // fill value
            if (host.getIdentity() == null) {
                host.setIdentity("");
            }
            host.setCreateTime(now);
        }
        host.setUpdateTime(now);
        boolean bool = hostService.saveOrUpdate(host);
        return Result.success(bool);
    }

    @DeleteMapping("/{id}")
    @Operation
    public Result<Boolean> delete(@PathVariable Long id) {
        Assert.notNull(id, "host id should not be null");
        Host host = hostService.getById(id);
        if (host.getK8sId() != null) {
            throw new RuntimeException("host is used by k8s, can not delete");
        }
        boolean bool = hostService.removeById(id);
        return Result.success(bool);
    }
}
