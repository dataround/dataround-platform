/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;

/**
 * Utility class
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Slf4j
public class ShellUtil {
    /**
     * Execute shell script
     *
     * @param cmd shell command or script file
     * @return execute status
     */
    public static boolean exeCmd(String cmd, File logFile) {
        boolean success = false;
        try {
            log.info("start to execute cmd: {}", cmd);
            long start = System.currentTimeMillis();
            ProcessBuilder processBuilder = new ProcessBuilder("bash", "-c", cmd);
            processBuilder.redirectErrorStream(true);
            processBuilder.redirectOutput(ProcessBuilder.Redirect.appendTo(logFile));
            Process process = processBuilder.start();
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                success = true;
            }
            log.info("cmd execute finish with code:{}, took:{}ms", exitCode, (System.currentTimeMillis() - start));
        } catch (InterruptedException | IOException e) {
            log.error(e.getMessage(), e);
            throw new RuntimeException(e.getMessage(), e);
        }
        return success;
    }

    public static String exeShell(String shellPath) {
        String logString = "";
        try {
            log.info("start to execute shell: {}", shellPath);
            File logFile = File.createTempFile("shell", ".log");
            long start = System.currentTimeMillis();
            ProcessBuilder processBuilder = new ProcessBuilder("bash", "-c", shellPath);
            processBuilder.redirectErrorStream(true);
            processBuilder.redirectOutput(ProcessBuilder.Redirect.appendTo(logFile));
            Process process = processBuilder.start();
            int exitCode = process.waitFor();
            logString = FileUtils.readFileToString(logFile, "UTF-8");
            log.info("cmd execute finish with code:{}, took:{}ms", exitCode, (System.currentTimeMillis() - start));
        } catch (InterruptedException | IOException e) {
            log.error(e.getMessage(), e);
            throw new RuntimeException(e.getMessage(), e);
        }
        return logString;
    }

}
