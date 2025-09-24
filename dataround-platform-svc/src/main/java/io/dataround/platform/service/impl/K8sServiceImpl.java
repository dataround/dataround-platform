/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.dataround.platform.entity.Host;
import io.dataround.platform.entity.K8sInfo;
import io.dataround.platform.mapper.HostMapper;
import io.dataround.platform.mapper.K8sInfoMapper;
import io.dataround.platform.service.K8sService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service class for k8s operations
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Service
public class K8sServiceImpl extends ServiceImpl<K8sInfoMapper, K8sInfo> implements K8sService {

    @Autowired
    private K8sInfoMapper k8sInfoMapper;
    @Autowired
    private HostMapper hostMapper;


    @Override
    public void saveK8sAndHosts(K8sInfo k8sInfo, List<? extends Host> hosts) {
        if (k8sInfo.getId() == null) {
            k8sInfoMapper.insert(k8sInfo);
        } else {
            k8sInfoMapper.updateById(k8sInfo);
        }
        Long k8sId = k8sInfo.getId();
        for (Host host : hosts) {
            if (host.getId() == null) {
                host.setK8sId(k8sId);
                hostMapper.insert(host);
            } else {
                hostMapper.updateById(host);
            }
        }
    }
}
