/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.utils;

import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.SftpATTRS;
import com.jcraft.jsch.SftpException;
import io.dataround.platform.SpringContextUtil;
import io.dataround.platform.WebConfig;
import io.dataround.platform.entity.Host;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.Collection;

/**
 * SSH utility class for remote server operations
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Slf4j

public class JschUtil {

    /**
     * execute shell command and return string value
     *
     * @param host remote host
     * @param cmd  shell command
     * @return execute result
     */
    public static String execCmdWithResult(Host host, String cmd) {
        return doExeCmd(host, cmd, null);
    }

    public static void exeCmd(Host host, String cmd, File logFile) {
        doExeCmd(host, cmd, logFile);
    }

    private static String doExeCmd(Host host, String cmd, File logFile) {
        Session session = null;
        ChannelExec channel = null;
        OutputStream outStream = null;
        try {
            session = getSession(host);
            channel = (ChannelExec) session.openChannel("exec");
            channel.setCommand(cmd);
            channel.setInputStream(null);
            channel.setErrStream(System.err);
            InputStream in = channel.getInputStream();
            InputStream err = channel.getErrStream();
            channel.connect();
            // handle result
            if (logFile != null) {
                outStream = new FileOutputStream(logFile, true);
                outStream.write(("=========logs for std output, cmd: " + cmd + "\n").getBytes());
                int exit = write2OutStream(channel, in, outStream);
                String result = "=========exit-status: " + channel.getExitStatus() + ", cmd: " + cmd + "\n";
                outStream.write(result.getBytes());
                if (exit != 0) {
                    outStream.write(("=========logs for err output, cmd: " + cmd + "\n").getBytes());
                    write2OutStream(channel, err, outStream);
                }
                return null;
            } else {
                outStream = new ByteArrayOutputStream();
                int exit = write2OutStream(channel, in, outStream);
                return ((ByteArrayOutputStream) outStream).toString(Charset.defaultCharset());
            }
        } catch (Exception e) {
            log.error("{}/{} occur exception", host.getHostName(), host.getIp(), e);
            throw new RuntimeException(e);
        } finally {
            IOUtils.closeQuietly(outStream);
            if (channel != null) {
                channel.disconnect();
            }
            if (session != null) {
                session.disconnect();
            }
        }
    }

    /**
     * if src is dir then keep directory to target
     *
     * @param host      target host
     * @param type      overwrite or append
     * @param targetDir target dir
     * @param src       file or dir
     */
    public static void scpFiles(Host host, int type, String targetDir, String src) {
        Session session = null;
        ChannelSftp channel = null;
        try {
            session = getSession(host);
            channel = (ChannelSftp) session.openChannel("sftp");
            channel.connect();
            File srcFile = new File(src);
            mkdirs(channel, targetDir);
            if (srcFile.isFile()) {
                putFile(channel, srcFile, targetDir, type);
            } else {
                Collection<File> allFiles = FileUtils.listFiles(srcFile, null, true);
                for (File f : allFiles) {
                    if (f.getPath().startsWith(srcFile.getPath())) {
                        String suffix = f.getPath().substring(srcFile.getPath().length());
                        // easy to test in windows env
                        suffix = suffix.replaceAll("\\\\", "/");
                        String subDir = suffix.substring(0, suffix.lastIndexOf("/"));
                        String fullPath = targetDir + suffix;
                        log.debug("{}/{} start copy {} to {}", host.getHostName(), host.getIp(), f.getPath(), fullPath);
                        mkdirs(channel, targetDir, subDir);
                        putFile(channel, f, fullPath, type);
                    } else {
                        log.warn("{}/{}Path not match: file path{}, sub file {}", host.getHostName(), host.getIp(), srcFile.getPath(), f.getPath());
                    }
                }
            }
        } catch (Exception e) {
            log.error("{}/{} occur exception", host.getHostName(), host.getIp(), e);
            throw new RuntimeException(e);
        } finally {
            if (channel != null) {
                channel.disconnect();
            }
            if (session != null) {
                session.disconnect();
            }
        }
    }

    private static void putFile(ChannelSftp channel, File srcFile, String target, int type) throws SftpException {
        try {
            SftpATTRS attrs = channel.lstat(target);
            if (srcFile.length() == attrs.getSize()) {
                log.info("file size '{}' equals src file, escape upload", target);
                return;
            }
        } catch (SftpException e) {
            if (e.id != ChannelSftp.SSH_FX_NO_SUCH_FILE) {
                log.error("lstat exception", e);
            }
        }
        channel.put(srcFile.getPath(), target, type);
        chmod(channel, srcFile, target);
    }

    private static void mkdirs(ChannelSftp channel, String dir) {
        mkdirs(channel, dir, null);
    }

    private static void mkdirs(ChannelSftp channel, String parent, String subDir) {
        String fullPath = "";
        if (subDir == null) {
            fullPath = parent;
        } else {
            if (parent.endsWith("/") && subDir.startsWith("/")) {
                fullPath = parent + subDir.substring(1);
            } else if (!parent.endsWith("/") && !subDir.startsWith("/")) {
                fullPath = parent + "/" + subDir;
            } else {
                fullPath = parent + subDir;
            }
        }
        String[] array = fullPath.split("/");
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i < array.length; i++) {
            String path = sb.append("/").append(array[i]).toString();
            try {
                channel.lstat(path);
            } catch (SftpException e) {
                // create dir if not exists
                if (e.id == ChannelSftp.SSH_FX_NO_SUCH_FILE) {
                    try {
                        channel.mkdir(path);
                    } catch (SftpException ex) {
                        log.error("mkdirs {} exception, maybe no create privileges, SftpException.id={}", path, ex.id, ex);
                    }
                } else {
                    log.error("check dir {} exist or not exception, SftpException.id={}", path, e.id, e);
                }
            }
        }
    }

    private static void chmod(ChannelSftp channel, File srcFile, String target) {
        // read
        int permissions = 256;
        // execute
        if (srcFile.canExecute()) {
            permissions += 64;
        }
        // write
        if (srcFile.canWrite()) {
            permissions += 128;
        }
        try {
            channel.chmod(permissions, target);
        } catch (SftpException e) {
            throw new RuntimeException(e);
        }
    }

    private static Session getSession(Host host) {
        WebConfig config = SpringContextUtil.getBean(WebConfig.class);
        try {
            JSch jsch = new JSch();
            Session session = jsch.getSession(host.getSshUser(), host.getIp(), host.getSshPort());
            //com.jcraft.jsch.Logger logger = new Slf4jLogger();
            //session.setLogger(logger);
            session.setConfig("PreferredAuthentications", "password");
            if (StringUtils.isNotBlank(host.getIdentity())) {
                jsch.addIdentity(host.getIdentity());
            } else {
                session.setPassword(host.getSshPwd());
            }
            session.setConfig("StrictHostKeyChecking", "no");
            session.connect();
            session.setTimeout(config.getJschSessionTimeout());
            log.info("Establish ssh connection to {}/{} with {}", host.getHostName(), host.getIp(), host.getSshUser());
            return session;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static int write2OutStream(ChannelExec channel, InputStream in, OutputStream outStream) throws IOException {
        // https://github.com/mwiede/jsch/blob/master/examples/Exec.java
        byte[] tmp = new byte[1024];
        while (true) {
            while (in.available() > 0) {
                int i = in.read(tmp, 0, 1024);
                if (i < 0)
                    break;
                outStream.write(tmp, 0, i);
            }
            if (channel.isClosed()) {
                if (in.available() > 0)
                    continue;
                return channel.getExitStatus();
            }
            try {
                Thread.sleep(100);
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
        }
    }
}
