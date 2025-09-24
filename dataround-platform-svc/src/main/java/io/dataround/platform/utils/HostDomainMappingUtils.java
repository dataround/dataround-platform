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
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
@Slf4j
public class HostDomainMappingUtils {
    //private static final String hostPath = "/etc/hosts";
    private static final String hostPath = "d:\\tmp\\hosts.txt";

    public static void addMapping(String mapping) {

    }

    public static void write(String... mappings) {
        try {
            // new domain map
            Map<String, String> domainMap = new LinkedHashMap<>();
            for (String mapping : mappings) {
                domainMap(mapping, domainMap);
            }
            // exists domainMap
            File hostFile = new File(hostPath);
            List<String> srcLines = FileUtils.readLines(hostFile, Charset.defaultCharset());
            Map<String, String> oldDomainMap = new HashMap<>();
            for (String mapping : srcLines) {
                domainMap(mapping, oldDomainMap);
            }
            //
            List<String> newLines = new ArrayList<>();
            for (String domain : domainMap.keySet()) {
                if (oldDomainMap.containsKey(domain)) {
                    if (domainMap.get(domain).equals(oldDomainMap.get(domain))) {
                        continue;
                    } else {
                        // ...
                        log.warn("domain {} already exists, but ip is different, old ip: {}, new ip: {}", domain, oldDomainMap.get(domain), domainMap.get(domain));
                    }
                } else {
                    newLines.add(domain + "    " + domainMap.get(domain));
                }
            }


            FileUtils.writeLines(new File(hostPath), newLines, false);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void domainMap(String mapping, Map<String, String> domainMap) {
        int idx = mapping.indexOf(" ");
        String ip = mapping.substring(0, idx);
        String domain = mapping.substring(idx).trim();
        domainMap.put(domain, ip);
    }

    public static void append(String domain, String ip) {
        File hostFile = new File(hostPath);
        String ipAndDomain = ip + "    " + domain + "\n";
        try {
            FileUtils.write(hostFile, ipAndDomain, Charset.defaultCharset(), true);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
