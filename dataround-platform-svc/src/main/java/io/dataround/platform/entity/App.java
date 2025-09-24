/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * Application entity class representing application information
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Data
@TableName("app")
public class App implements Serializable {
    // PK
    @Parameter(name = "id", description = "update app if id exists")
    @TableId(type = IdType.AUTO)
    private Long id;
    // k8s id
    @Parameter(name = "k8sId", description = "k8s id", required = true)
    @TableField("k8s_id")
    private Long k8sId;
    // k8s namespace
    @TableField("k8s_ns")
    private String k8sNs;
    // name
    @Parameter(name = "name", description = "host name", required = true)
    private String name;
    // description
    @TableField("\"desc\"")
    private String desc;
    private Boolean installed;

    // record create time
    @Parameter(hidden = true)
    private Date createTime;
    // record update time
    @Parameter(hidden = true)
    private Date updateTime;

    // Non db field, 1: ok 2: abnormal
    @TableField(exist = false)
    @Parameter(hidden = true)
    private Integer status;

}
