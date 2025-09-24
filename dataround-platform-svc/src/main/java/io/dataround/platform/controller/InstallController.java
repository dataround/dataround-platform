/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.controller;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.fabric8.kubernetes.api.model.HasMetadata;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.dataround.platform.WebConfig;
import io.dataround.platform.common.Result;
import io.dataround.platform.controller.form.InstallAppForm;
import io.dataround.platform.entity.App;
import io.dataround.platform.entity.Config;
import io.dataround.platform.entity.K8sInfo;
import io.dataround.platform.entity.vo.HostVO;
import io.dataround.platform.service.ConfigService;
import io.dataround.platform.service.AppService;
import io.dataround.platform.service.HostService;
import io.dataround.platform.service.K8sService;
import io.dataround.platform.utils.Constants;
import io.dataround.platform.utils.EntityToVOUtils;
import io.dataround.platform.utils.KubeUtils;
import io.dataround.platform.utils.ShellUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Installation controller for Kubernetes cluster and application installation operations
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Slf4j
@RestController
@RequestMapping("/api/install")
@Tag(name = "install", description = "install info")
public class InstallController {
    @Autowired
    private K8sService k8sService;
    @Autowired
    private HostService hostService;
    @Autowired
    private AppService appService;
    @Autowired
    private ConfigService configService;
    @Autowired
    protected WebConfig config;

    @PostMapping("/app/install/{appId}")
    @Operation(summary = "Install single app by appId")
    public Result<String> installSingleApp(@PathVariable Long appId) {
        String ns = "default";
        try {
            // Get app config from database
            App appInfo = appService.getById(appId);
            if (appInfo == null) {
                return Result.error("App not found with id: " + appId);
            }
            // Get kubernetes client
            KubernetesClient client = KubeUtils.getKubeClient();
            LambdaQueryWrapper<Config> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Config::getAppName, appInfo.getName());
            List<Config> configs = configService.list(queryWrapper);
            for (Config config : configs) {
                String content = config.getValue();
                List<HasMetadata> resources = client.load(new ByteArrayInputStream(content.getBytes())).inNamespace(ns).get();
                for (HasMetadata resource : resources) {
                    client.resource(resource).inNamespace(ns).serverSideApply();
                    log.debug("serverSideApply {}. {}", config.getName(), resource.toString());
                }
            }
            // update app status
            appInfo.setInstalled(true);
            appInfo.setUpdateTime(new Date());
            appService.saveOrUpdate(appInfo);
            return Result.success("Successfully installed app: " + appInfo.getName());
        } catch (Exception e) {
            log.error("Failed to install app with id: " + appId, e);
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/app/uninstall/{appId}")
    @Operation(summary = "Uninstall single app by appId")
    public Result<String> uninstallSingleApp(@PathVariable Long appId) {
        String ns = "default";
        try {
            // Get app config from database
            App appInfo = appService.getById(appId);
            if (appInfo == null) {
                return Result.error("App not found with id: " + appId);
            }
            // Get kubernetes client
            KubernetesClient client = KubeUtils.getKubeClient();
            LambdaQueryWrapper<Config> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Config::getAppName, appInfo.getName());
            List<Config> configs = configService.list(queryWrapper);
            for (Config config : configs) {
                String content = config.getValue();
                List<HasMetadata> resources = client.load(new ByteArrayInputStream(content.getBytes())).inNamespace(ns).get();
                client.resourceList(resources).delete();
            }
            // update app status
            appInfo.setInstalled(false);
            appInfo.setUpdateTime(new Date());
            appService.saveOrUpdate(appInfo);
            return Result.success("Successfully uninstalled app: " + appInfo.getName());
        } catch (Exception e) { 
            log.error("Failed to uninstall app with id: " + appId, e);
            return Result.error(e.getMessage());
        }
    }


    /**
     * TODO: HDFS dangerous operation
     * Only execute the first time installation, and the user needs to be reminded whether to format again after reinstallation
     * if [ -f /hadoop/hdfs/data/current/VERSION ]; then
     *   echo "HDFS is already initialized"
     * elif [ -f /hadoop/hdfs/data/current/VERSION.lock ]; then
     *   echo "HDFS is already initialized"
     * else
     *   echo "HDFS is not initialized yet. Waiting..."
     *   hdfs namenode -format cluster1
     * fi
     */
    @PostMapping("/apps")
    public Result<String> installApps(@RequestBody InstallAppForm appForm) {
        K8sInfo k8sInfo = k8sService.getById(appForm.getK8sId());
        List<HostVO> hosts = EntityToVOUtils.toHostVOs(hostService.selectByK8sId(appForm.getK8sId()));
        List<HostVO> workerHosts = hosts.stream().filter(host -> {
            return host.getRole().equals(Constants.HOST_ROLE_WORKER);
        }).toList();
        try {
            // apply to k8s
            KubernetesClient client = KubeUtils.getKubeClient();
            List<File> yamlFiles = new ArrayList<>();
            File[] appFolders = new File(config.getAppDir()).listFiles();
            assert appFolders != null;
            for (File appDir : appFolders) {
                // escape file
                if (appDir.isFile()) {
                    continue;
                }
                String appName = appDir.getName();
                // check app.json exists or not
                File appInfo = new File(appDir, appName + ".json");
                if (appInfo.exists()) {
                    String content = IOUtils.toString(new FileInputStream(appInfo), Charset.defaultCharset());
                    JSONObject json = JSONObject.parseObject(content);
                    appName = json.getString("name");
                }
                // check conf
                File[] confFiles = appDir.listFiles();
                if (confFiles == null) {
                    continue;
                }
                for (File confFile : confFiles) {
                    if (!confFile.isFile()) {
                        continue;
                    }
                    String confFileName = confFile.getName();
                    String lowercaseConfFileName = confFileName.toLowerCase();
                    String clusterPath = String.format(config.getYamlTmpPath(), k8sInfo.getName());
                    clusterPath += "/" + appDir.getName();
                    if (lowercaseConfFileName.endsWith(".yaml")) {
                        File dstFile = new File(clusterPath, confFileName);
                        FileUtils.copyFile(confFile, dstFile);
                        yamlFiles.add(dstFile);
                    } else if (lowercaseConfFileName.endsWith(".sh")) {
                        String logShell = ShellUtil.exeShell(confFile.getAbsolutePath());
                        log.info("execute shell result: {}", logShell);
                    } else {
                        log.warn("Ignore file {}, neither yaml nor ftl file", confFileName);
                    }
                }

            }
            for (File yamlFile : yamlFiles) {
                log.debug("prepare for apply {}", yamlFile.getAbsolutePath());                
                List<HasMetadata> resources = client.load(new FileInputStream(yamlFile)).inNamespace(appForm.getNs()).get();
                for (HasMetadata resource : resources) {
                    client.resource(resource).inNamespace(appForm.getNs()).serverSideApply();
                    log.debug("serverSideApply {}. {}", yamlFile.getName(), resource.toString());
                }
            }
        } catch (IOException e) {
            log.error("IOException", e);
            return Result.error(e.getMessage());
        }
        return Result.success();
    }

    @GetMapping("/appPacks")
    public Result<List<App>> appPacks(Long k8sId, String ns) {
        QueryWrapper<App> wrapper = new QueryWrapper<>();
        wrapper.orderByAsc("name");
        List<App> apps = appService.list(wrapper);
        return Result.success(apps);
    }

}
