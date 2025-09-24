/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.dataround.platform.entity.Host;
import io.dataround.platform.entity.K8sInfo;

import java.util.List;

/**
 * Service interface for k8s operations
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
public interface K8sService extends IService<K8sInfo> {

    public void saveK8sAndHosts(K8sInfo k8SInfo, List<? extends Host> hosts);
}
