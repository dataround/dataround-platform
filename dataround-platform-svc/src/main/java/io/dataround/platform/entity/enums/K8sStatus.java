/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.entity.enums;

/**
 * enum for k8sstatus functionality
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
public enum K8sStatus {
    /**
     * init: not install
     */
    INITIAL(0), INSTALLING(1), OK(3), ABNORMAL(4);
    private final int val;

    K8sStatus(int val) {
        this.val = val;
    }

    public int value() {
        return val;
    }
}

