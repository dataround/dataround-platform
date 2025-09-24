/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import io.dataround.platform.entity.Host;

import java.util.List;

/**
 * Service interface for host operations
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
public interface HostService  extends IService<Host> {

    Page<Host> selectList(Page<Host> page, QueryWrapper<Host> wrapper);

    List<Host> selectByK8sId(Long k8sId);

    // license host
    List<Host> selectMainHost();
}
