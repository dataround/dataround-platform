/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.init;

import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson2.JSONObject;

import io.micrometer.common.util.StringUtils;
import io.dataround.platform.WebConfig;
import io.dataround.platform.entity.App;
import io.dataround.platform.entity.Config;
import io.dataround.platform.service.ConfigService;
import io.dataround.platform.service.AppService;

/**
 * Application Initializer
 * Executes initialization tasks after Spring Boot startup is complete
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Slf4j
@Component
public class ApplicationInitializer implements CommandLineRunner {

    @Autowired
    private ConfigService configService;
    @Autowired
    private AppService appService;

    @Autowired
    private WebConfig config;

    @Override
    public void run(String... args) {
        log.info("Application initialization started...");

        // Add initialization tasks here
        // For example: loading configurations, initializing caches, warming up data,
        // etc.
        // check new apps in apps dir
        discoverNewApps();
        log.info("Application initialization completed");
    }

    private void discoverNewApps() {
        List<App> apps = new ArrayList<>();
        List<Config> configs = new ArrayList<>();
        File[] files = new File(config.getAppDir()).listFiles();
        if (files == null) {
            log.warn("No apps found in {}", config.getAppDir());
            return;
        }
        List<App> dbApps = appService.list();
        Set<String> dbAppSet = dbApps.stream().map(App::getName).collect(Collectors.toSet());
        // handle each app
        for (File appDir : files) {
            if (appDir.isFile()) {
                continue;
            }
            String appName = appDir.getName();
            String desc = "";
            // check app.json exists or not
            File appInfo = new File(appDir, appName + ".json");
            try {
                if (appInfo.exists()) {
                    String content = IOUtils.toString(new FileInputStream(appInfo), Charset.defaultCharset());
                    if (StringUtils.isBlank(content)) {
                        continue;
                    }
                    JSONObject json = JSONObject.parseObject(content);
                    appName = json.getString("name");
                    desc = json.getString("desc");
                }

                if (dbAppSet.contains(appName)) {
                    log.info("app {} already exists, skip", appName);
                    continue;
                }
                App app = new App();
                Date now = new Date();
                app.setK8sId(1L);
                app.setK8sNs("default");
                app.setName(appName);
                app.setDesc(desc);
                app.setInstalled(false);
                app.setCreateTime(now);
                app.setUpdateTime(now);
                apps.add(app);
                // check conf
                File[] yamlFiles = appDir.listFiles();
                if (yamlFiles == null) {
                    continue;
                }
                for (File yamlFile : yamlFiles) {
                    String fileName = yamlFile.getName().toLowerCase();
                    if (!yamlFile.isFile() || !fileName.endsWith(".yaml") && !fileName.endsWith(".yml")) {
                        continue;
                    }
                    configs.addAll(readConfigMap(yamlFile, appName));
                }
            } catch (IOException e) {
                log.error("Failed to read app info for {}, ignore it", appName, e);
            }
        }
        appService.saveBatch(apps);
        configService.saveBatch(configs);
    }

    private List<Config> readConfigMap(File yamlFile, String appName) throws IOException {
        String name = "";
        String kind = "";
        int startIndex = 0;
        boolean entryMetadata = false;
        Date now = new Date();
        List<Config> configs = new ArrayList<>();
        List<String> lines = FileUtils.readLines(yamlFile, Charset.defaultCharset());
        // foreach line
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.startsWith("kind:")) {
                kind = line.substring(5).trim();
            }
            if (line.startsWith("metadata:")) {
                entryMetadata = true;
                continue;
            }
            if (entryMetadata && line.trim().startsWith("name:")) {
                name = line.trim().substring(5).trim();
            }
            if (entryMetadata && !line.startsWith(" ")) {
                entryMetadata = false;
            }
            // new section start
            if (line.startsWith("---")) {
                if (StringUtils.isNotBlank(kind)) {
                    StringBuilder sb = new StringBuilder();
                    lines.subList(startIndex, i).forEach(l -> sb.append(l).append("\n"));
                    Config config = new Config();
                    config.setAppName(appName);
                    config.setName(name);
                    config.setKind(kind);
                    config.setValue(sb.toString());
                    config.setVersion(1);
                    config.setCreateTime(now);
                    config.setUpdateTime(now);
                    configs.add(config);
                }
                startIndex = i + 1;
                kind = "";
            }
        }
        if (StringUtils.isNotBlank(kind)) {
            StringBuilder sb = new StringBuilder();
            lines.subList(startIndex, lines.size()).forEach(l -> sb.append(l).append("\n"));
            Config config = new Config();
            config.setAppName(appName);
            config.setName(name);
            config.setKind(kind);
            config.setValue(sb.toString());
            config.setVersion(1);
            config.setCreateTime(now);
            config.setUpdateTime(now);
            configs.add(config);
        }
        return configs;
    }

}
