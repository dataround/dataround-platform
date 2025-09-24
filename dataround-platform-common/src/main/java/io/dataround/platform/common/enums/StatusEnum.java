/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.common.enums;

/**
 * Status enumeration enum defining common status values
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
public enum StatusEnum {

    OK("1", "Ok"), DISABLE("2", "Disable");

    private final String code;
    private final String info;

    StatusEnum(String code, String info) {
        this.code = code;
        this.info = info;
    }

    public String getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
