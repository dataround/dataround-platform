/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */


package io.dataround.platform.utils;

import io.fabric8.kubernetes.api.model.ConfigMapList;
import io.fabric8.kubernetes.api.model.Node;
import io.fabric8.kubernetes.api.model.NodeList;
import io.fabric8.kubernetes.api.model.PodList;
import io.fabric8.kubernetes.api.model.Quantity;
import io.fabric8.kubernetes.api.model.StatusDetails;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.ConfigBuilder;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import io.fabric8.kubernetes.client.dsl.ContainerResource;
import io.fabric8.kubernetes.client.dsl.PodResource;
import io.dataround.platform.common.CircularArray;
import io.dataround.platform.common.RowLog;
import io.dataround.platform.entity.Host;
import io.dataround.platform.entity.enums.K8sStatus;
import io.dataround.platform.entity.vo.AppStatus;
import io.dataround.platform.entity.vo.HostVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.FastDateFormat;
import org.springframework.util.Assert;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Kubernetes utility class
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Slf4j
public class KubeUtils {

    public static KubernetesClient getKubeClient() {
        String kubeConfig = System.getProperty("user.home") + "/.kube/config";
        try (InputStream inputStream = new FileInputStream(kubeConfig)) {
            // temp modify: Caused by: javax.net.ssl.SSLPeerUnverifiedException: Hostname 10.8.0.10 not verified
            Config config = new ConfigBuilder().withTrustCerts(true).build();
            return new KubernetesClientBuilder().withConfig(inputStream).withConfig(config).build();
        } catch (IOException e) {
            log.error("IOException", e);
            throw new RuntimeException("Create KubernetesClient error", e);
        }
    }

    public static List<AppStatus> getPodStatusWithLabel(String label, String value) {
        KubernetesClient client = KubeUtils.getKubeClient();
        PodList podList = client.pods().withLabel(label, value).list();
        List<AppStatus> appStatusList = new ArrayList<>();
        podList.getItems().forEach(pod -> {
            AppStatus appStatus = new AppStatus();
            appStatus.setName(pod.getMetadata().getName());
            appStatus.setNs(pod.getMetadata().getNamespace());
            int restartCount = pod.getStatus().getContainerStatuses().get(0).getRestartCount();
            appStatus.setRestartCount(restartCount);
            long createTimestamp = System.currentTimeMillis();
            try {
                // 2024-11-18T03:14:28Z
                String strCreateTime = pod.getMetadata().getCreationTimestamp();
                createTimestamp = FastDateFormat.getInstance("yyyy-MM-dd'T'HH:mm:ss'Z'").parse(strCreateTime).getTime();
            } catch (ParseException e) {
                log.warn("parse creationTimestamp error", e);
            }
            // TODO FIXME replace timezone +8
            appStatus.setAge(System.currentTimeMillis() - 8 * 3600000 - createTimestamp);
            pod.getStatus().getConditions().forEach(pc -> {
                if ("Ready".equals(pc.getType())) {
                    appStatus.setStatus(pc.getStatus());
                    return;
                }
            });
            appStatusList.add(appStatus);
        });
        return appStatusList;
    }

    public static Map<String, String> getConfig(String lblKey, String lblValue) {
        KubernetesClient client = getKubeClient();
        Map<String, String> resultMap = new LinkedHashMap<>();
        ConfigMapList cmList = client.configMaps().withLabel(lblKey, lblValue).list();
        cmList.getItems().forEach(cm -> {
            String confName = cm.getMetadata().getName();
            Map<String, String> map = cm.getData();
            StringBuilder sb = new StringBuilder();
            for (String key : map.keySet()) {
                String lowerKey = key.toLowerCase();
                // fabric8 does not know whether the configuration item is a file or text, and can only judge by the suffix
                // if the configuration item is text, but ends with .yaml, .yml, .xml, .properties, it will be incorrectly displayed as a file
                if (lowerKey.endsWith(".yaml") || lowerKey.endsWith(".yml") || lowerKey.endsWith(".xml") || lowerKey.endsWith(".properties")) {
                    resultMap.put(confName + " " + key, map.get(key));
                } else {
                    sb.append(key).append(": ").append(map.get(key)).append("\n");
                }
            }
            if (!sb.isEmpty()) {
                resultMap.put(confName, sb.toString());
            }
        });
        return resultMap;
    }

    public static List<String> getPodNames(String lblKey, String lblValue) {
        List<String> podNames = new ArrayList<>();
        KubernetesClient client = getKubeClient();
        PodList podList = client.pods().withLabel(lblKey, lblValue).list();
        podList.getItems().forEach(pod -> {
            String podName = pod.getMetadata().getName();
            podNames.add(podName);
        });
        return podNames;
    }

    /**
     * FIXME: log is not end with \n, and then read log, next read from next line???
     *
     * @param namespace
     * @param podName
     * @param offset
     * @param count
     * @return List<RowLog>
     */
    public static List<RowLog> getLogs(String namespace, String podName, Integer offset, Integer count) {
        Assert.notNull(count, "log's row count should not be null");
        KubernetesClient client = getKubeClient();
        // TODO using tailingLines
        PodResource podResource = client.pods().inNamespace(namespace).withName(podName);
        ContainerResource containerResource = null;
        if (podName.startsWith("prometheus-k8s")) {
            containerResource = podResource.inContainer("prometheus");
        } else if (podName.startsWith("node-exporter")) {
            containerResource = podResource.inContainer("node-exporter");
        }
        Reader reader = containerResource != null ? containerResource.getLogReader() : podResource.getLogReader();
        BufferedReader br = new BufferedReader(reader);
        CircularArray<RowLog> circularArray = new CircularArray<>(count);
        try {
            int idx = 0;
            String line = null;
            while ((line = br.readLine()) != null) {
                if (offset != null) {
                    if (idx < offset || idx >= offset + count) {
                        idx++;
                        continue;
                    }
                    RowLog log = new RowLog(idx, line);
                    circularArray.add(log);
                } else {
                    RowLog log = new RowLog(idx, line);
                    circularArray.add(log);
                }
                idx++;
            }
        } catch (IOException e) {
            log.error("Read pod's logs exception", e);
        } finally {
            try {
                br.close();
            } catch (IOException e) {
                log.warn(e.getMessage());
            }
        }
        return circularArray.getAll();
    }

    public static K8sStatus getClusterStatus() {
        KubernetesClient client = getKubeClient();
        NodeList nodes = client.nodes().list();
        boolean ready = true;
        for (Node node : nodes.getItems()) {
            String phase = node.getStatus().getPhase();
            log.debug("k8s status of node {}: {}", node.getMetadata().getName(), phase);
            if (!(phase == null || "Ready".equalsIgnoreCase(phase))) {
                ready = false;
            }
        }
        return ready ? K8sStatus.OK : K8sStatus.ABNORMAL;
    }

    public static List<HostVO> getNodeInfos(List<Host> hosts) {
        List<HostVO> vos = EntityToVOUtils.toHostVOs(hosts);
        Map<String, HostVO> voHashMap = new LinkedHashMap<>();
        for (HostVO vo : vos) {
            voHashMap.put(vo.getHostName(), vo);
        }
        KubernetesClient client = getKubeClient();
        for (Node node : client.nodes().list().getItems()) {
            String name = node.getMetadata().getName();
            String phase = node.getStatus().getPhase();
            HostVO vo = voHashMap.get(name);
            log.debug("k8s status of node {}: {}", node.getMetadata().getName(), phase);
            if (phase == null || "Ready".equalsIgnoreCase(phase)) {
                vo.setStatus(Constants.HOST_STATUS_OK);
            } else {
                vo.setStatus(Constants.HOST_STATUS_ABNORMAL);
            }
            Map<String, Quantity> capacity = node.getStatus().getCapacity();
            vo.setCpu(Integer.parseInt(capacity.get("cpu").toString()));
            vo.setMemory(Double.parseDouble(Quantity.getAmountInBytes(capacity.get("memory")).toString()));
        }
        return voHashMap.values().stream().toList();
    }

    public static void restartPod(String ns, String podName) {
        List<StatusDetails> statusDetails = getKubeClient().pods().inNamespace(ns).withName(podName).delete();
        if (statusDetails != null && !statusDetails.isEmpty()) {
            log.info("restart pod {} in namespace {} success with statusDetails", podName, ns);
        } else {
            log.info("restart pod {} in namespace {} success", podName, ns);
        }
    }

    public static void main(String[] args) {
        List<AppStatus> list = getPodStatusWithLabel("app", "zk");
        list.forEach(s -> {
            System.out.println(s.getName());
        });
    }
}
