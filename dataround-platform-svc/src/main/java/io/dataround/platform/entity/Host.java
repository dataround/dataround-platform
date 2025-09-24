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
 * Host entity class representing host information and configuration
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Data
@TableName("host")
public class Host implements Serializable {
    // PK
    @Parameter(name = "id", description = "update host if id exists")
    @TableId(type = IdType.AUTO)
    private Long id;
    // name
    @Parameter(example = "vm1.test.com", required = true)
    private String hostName;
    // host ip
    @Parameter(example = "192.168.1.10", required = true)
    private String ip;
    // ssh port
    @Parameter(example = "22", required = true)
    private Integer sshPort;
    // ssh user
    @Parameter(required = true)
    private String sshUser;
    // ssh passwd
    private String sshPwd;
    // identity login if not blank, eg. /home/user/.ssh/id_rsa
    private String identity;
    // cpu core
    @TableField(exist = false)
    private Integer cpu;
    // memory KB
    @TableField(exist = false)
    private Double memory;
    // k8s id
    @Parameter(required = true)
    @TableField("k8s_id")
    private Long k8sId;
    // k8s role: m: master, w: worker
    @Parameter(required = true)
    @TableField("k8s_role")
    private String role;
    // create user
    private Long creatorId;
    // record create time
    @Parameter(hidden = true)
    private Date createTime;
    @Parameter(hidden = true)
    // record update time
    private Date updateTime;

    // Non db field, 1: ok 2: abnormal
    @TableField(exist = false)
    private Integer status;
}
