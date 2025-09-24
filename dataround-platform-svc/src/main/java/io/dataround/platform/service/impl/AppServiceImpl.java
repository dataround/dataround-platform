/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.dataround.platform.entity.App;
import io.dataround.platform.mapper.AppMapper;
import io.dataround.platform.service.AppService;
import org.springframework.stereotype.Service;

/**
 * Service class for app operations
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Service
public class AppServiceImpl extends ServiceImpl<AppMapper, App> implements AppService {
   
}
