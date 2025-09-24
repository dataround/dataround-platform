/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.controller.form;

import lombok.Data;

import java.util.List;

/**
 * Entity class representing installappform data
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Data
public class InstallAppForm {
    private Long k8sId;
    private String ns;
    private List<String> apps;

}
