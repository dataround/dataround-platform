/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import io.dataround.platform.common.Result;
import io.dataround.platform.entity.Host;
import io.dataround.platform.entity.K8sInfo;
import io.dataround.platform.entity.enums.K8sStatus;
import io.dataround.platform.entity.vo.HostVO;
import io.dataround.platform.entity.vo.K8sVO;
import io.dataround.platform.service.HostService;
import io.dataround.platform.service.K8sService;
import io.dataround.platform.utils.Constants;
import io.dataround.platform.utils.KubeUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * Kubernetes controller for cluster management and monitoring operations
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Slf4j
@RestController
@RequestMapping("/api/k8s")
@Tag(name = "k8s", description = "k8s info")
public class K8SController {
    @Autowired
    private K8sService k8sService;
    @Autowired
    private HostService hostService;

    @GetMapping("/info")
    @Operation
    public Result<K8sVO> info(@Parameter(hidden = true) Page<K8sInfo> page) {
        K8sInfo k8s = k8sService.getOne(null);
        // if k8s is not exist, return empty
        if (k8s == null) {
            return Result.success();
        }
        List<Host> hosts = hostService.selectByK8sId(k8s.getId());
        K8sVO k8sVO = new K8sVO();
        k8sVO.setDbK8s(k8s);
        K8sStatus status = KubeUtils.getClusterStatus();
        k8sVO.setStatus(status.value());
        List<HostVO> vos = KubeUtils.getNodeInfos(hosts);
        k8sVO.setHosts(vos);
        return Result.success(k8sVO);
    }

    /*@GetMapping("/{id}/namespaces")
    @Operation
    public Result<List<String>> namespaces(@PathVariable Long id) {
        List<String> results = new ArrayList<>(4);
        String kubeConfig = System.getProperty("user.home") + "/.kube/config";
        try (InputStream inputStream = new FileInputStream(kubeConfig);
             KubernetesClient client = new KubernetesClientBuilder().withConfig(inputStream).build()) {
            NamespaceList namespaceList = client.namespaces().list();
            namespaceList.getItems().forEach(ns -> results.add(ns.getMetadata().getName()));
        } catch (IOException e) {
            log.error("retrieve namespace IOException", e);
            throw new MydpException(e);
        }
        return new Result<>(results);
    }*/



    @PostMapping("/saveOrUpdate")
    @Operation
    public Result<String> saveOrUpdate(@RequestBody K8sVO k8sVO) {
        Date now = new Date();
        k8sVO.setUpdateTime(now);
        if (k8sVO.getId() == null) {
            // do update
            k8sVO.setCreateTime(now);
            k8sVO.setStatus(K8sStatus.INITIAL.value());
        }
        for (Host host : k8sVO.getHosts()) {
            host.setCreateTime(now);
            host.setUpdateTime(now);
            if (host.getRole().contains("master")) {
                host.setRole(Constants.HOST_ROLE_MASTER);
            } else if (host.getRole().contains("worker")) {
                host.setRole(Constants.HOST_ROLE_WORKER);
            }
        }
        k8sService.saveK8sAndHosts(k8sVO, k8sVO.getHosts());
        // return k8s id string, because of js accuracy
        return Result.success(k8sVO.getId().toString());
    }

    @DeleteMapping("/delete/{id}")
    @Operation
    public Result<String> delete(@PathVariable Long id) {
        Assert.notNull(id, "k8s id should not be null");
        boolean bool = k8sService.removeById(id);
        if (!bool) {
            return Result.error("delete k8s failed");
        } else {
            return Result.success();
        }
    }

}
