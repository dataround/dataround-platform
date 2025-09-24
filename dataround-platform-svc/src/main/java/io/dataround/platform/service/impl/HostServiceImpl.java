/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.dataround.platform.entity.Host;
import io.dataround.platform.mapper.HostMapper;
import io.dataround.platform.service.HostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service class for host management
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Service
public class HostServiceImpl extends ServiceImpl<HostMapper, Host> implements HostService {

    @Autowired
    private HostMapper hostMapper;

    @Override
    public Page<Host> selectList(Page<Host> page, QueryWrapper<Host> wrapper) {
        return hostMapper.selectPage(page, wrapper);
    }

    @Override
    public List<Host> selectByK8sId(Long k8sId) {
        QueryWrapper<Host> wrapper = new QueryWrapper<>();
        wrapper.eq("k8s_id", k8sId);
        return hostMapper.selectList(wrapper);
    }

    @Override
    public List<Host> selectMainHost() {
        QueryWrapper<Host> wrapper = new QueryWrapper<>();
        wrapper.orderByAsc("role");
        wrapper.orderByAsc("id");
        wrapper.last("limit 2");
        return hostMapper.selectList(wrapper);
    }
}
