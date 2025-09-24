/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.utils;

import io.dataround.platform.entity.Host;
import io.dataround.platform.entity.vo.HostVO;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility class
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
public class EntityToVOUtils {

    public static List<HostVO> toHostVOs(List<Host> hosts) {
        List<HostVO> hostVos = new ArrayList<>(hosts.size());
        hosts.forEach(host -> {
            HostVO vo = new HostVO();
            BeanUtils.copyProperties(host, vo);
            vo.setHostName(host.getHostName());
            int idx = host.getHostName().indexOf(".");
            String shortName = idx != -1 ? host.getHostName().substring(0, idx) : host.getHostName();
            vo.setShortName(shortName);
            hostVos.add(vo);
        });
        return hostVos;
    }
}
