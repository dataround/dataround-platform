/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.entity.vo;

import io.dataround.platform.entity.Host;

/**
 * Entity class representing hostvo data
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
public class HostVO extends Host {

    private String shortName;

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }


}
