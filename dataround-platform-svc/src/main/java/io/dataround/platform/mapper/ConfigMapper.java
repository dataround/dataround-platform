/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.dataround.platform.entity.Config;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper interface for app config operations
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Mapper
public interface ConfigMapper extends BaseMapper<Config> {
}
