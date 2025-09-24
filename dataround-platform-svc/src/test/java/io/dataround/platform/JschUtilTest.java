/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform;

import io.dataround.platform.entity.Host;
import io.dataround.platform.utils.JschUtil;
import org.junit.Test;

import static com.jcraft.jsch.ChannelSftp.OVERWRITE;

/**
 * Utility class providing JschUtilTest
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
public class JschUtilTest {
    @Test
    public void testScpFiles() {
        Host host = new Host();
        host.setIp("10.122.84.239");
        host.setSshUser("root");
        host.setSshPwd("1q2wazsx");
        host.setSshPort(22);
        String targetDir = "/opt/test1/test2";
        String src = "D:\\tmp\\packages";
        JschUtil.scpFiles(host, OVERWRITE, targetDir, src);
    }

    @Test
    public void testExeCmd() {
        //String cmd = "/opt/mydp-v1.0/mydp_k8s/k8s_install.sh token";
        //File logFile = new File("d:/tmp/xxx.log");
        //exeCmd(host, cmd, logFile);
        //String str = execCmdWithResult(host, cmd);
        //System.out.println(str);
    }
}
