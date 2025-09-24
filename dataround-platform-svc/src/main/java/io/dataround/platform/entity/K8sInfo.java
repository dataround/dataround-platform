/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;

import java.util.Date;

/**
 * Kubernetes information entity class representing cluster information
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Data
@TableName("k8s_info")
public class K8sInfo {
    // PK
    @TableId(type = IdType.AUTO)
    private Long id;
    // cluster name
    @Parameter(required = true, description = "k8s name")
    private String name;
    // k8s service subnet
    @Parameter(required = true, example = "10.96.0.0/12")
    private String svcSubnet;
    // k8s pod subnet
    @Parameter(required = true, example = "10.244.0.0/16")
    private String podSubnet;
    // container data dir
    @Parameter(required = true, example = "/data/container/")
    private String containerDataDir;
    // kube config
    private String kubeConfig;
    @Parameter(hidden = true)
    private Integer status;
    // record create time
    @Parameter(hidden = true)
    private Date createTime;
    // record update time
    @Parameter(hidden = true)
    private Date updateTime;
}
