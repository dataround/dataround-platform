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
 * App Configuration
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@TableName("config")
@Data
public class Config implements Serializable {
    @Parameter(name = "id", description = "config")
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("app_name")
    private String appName;
    private String kind;
    private String name;
    private String value;
    private Integer version;
    private Date createTime;
    private Date updateTime;
}
