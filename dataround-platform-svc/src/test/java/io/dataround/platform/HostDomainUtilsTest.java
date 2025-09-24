/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform;

import io.dataround.platform.utils.HostDomainUtils;
import org.junit.Test;

/**
 * Utility class providing HostDomainUtilsTest
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
public class HostDomainUtilsTest {

    @Test
    public void testAddMapping() {
        HostDomainUtils.addMapping("10.122.85.198", "registry.mydp.ioo1");
    }
}
