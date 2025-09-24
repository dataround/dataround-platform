/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.entity.vo;

import io.dataround.platform.entity.K8sInfo;
import org.springframework.beans.BeanUtils;

import java.util.List;

/**
 * Entity class representing k8svo data
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
public class K8sVO extends K8sInfo {

    private List<HostVO> hosts;

    public List<HostVO> getHosts() {
        return hosts;
    }

    public void setHosts(List<HostVO> hosts) {
        this.hosts = hosts;
    }

    public void setDbK8s(K8sInfo k8s) {
        BeanUtils.copyProperties(k8s, this);
    }


}

