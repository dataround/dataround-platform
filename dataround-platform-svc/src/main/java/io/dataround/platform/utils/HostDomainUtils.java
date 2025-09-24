/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.utils;

import io.dataround.platform.PlatformException;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Host domain utility class for domain mapping and host resolution operations
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
public class HostDomainUtils {
    private static final String hostPath = "/etc/hosts";

    public static void addMapping(IpDomain ipDomain) {
        List<IpDomain> list = new ArrayList<>(2);
        list.add(ipDomain);
        addMappings(list);
    }

    /**
     * A line of multi-domain with a ip is not supported
     *
     * @param ip
     * @param domain
     */
    public static void addMapping(String ip, String domain) {
        List<IpDomain> list = new ArrayList<>(2);
        list.add(new IpDomain(ip, domain));
        addMappings(list);
    }

    public static void addMappings(List<IpDomain> ipDomains) {
        try {
            // exists domainMap
            File hostFile = new File(hostPath);
            List<String> srcLines = FileUtils.readLines(hostFile, Charset.defaultCharset());
            Map<String, String> oldDomainMap = new HashMap<>();
            for (String line : srcLines) {
                line = line.trim();
                if (line.startsWith("#") || line.isBlank()) {
                    continue;
                }
                List<IpDomain> items = IpDomain.from(line);
                items.forEach(item -> oldDomainMap.put(item.getDomain().toLowerCase(), item.getIp()));
            }
            // do add new mappings
            List<String> newLines = new ArrayList<>();
            for (IpDomain item : ipDomains) {
                String domain = item.getDomain().toLowerCase();
                if (oldDomainMap.containsKey(domain)) {
                    if (oldDomainMap.get(domain).equals(item.getIp())) {
                        continue;
                    } else {
                        // domain config conflict
                        String errMsg = String.format("The domain of '%s' already points to another ip: %s, expect: %s", domain, oldDomainMap.get(domain), item.getIp());
                        throw new PlatformException(errMsg);
                    }
                } else {
                    newLines.add(item.getMapping());
                }
            }
            FileUtils.writeLines(new File(hostPath), newLines, true);
        } catch (IOException e) {
            throw new PlatformException(e);
        }
    }

    public static class IpDomain {
        @Getter
        @Setter
        private String ip;
        @Getter
        @Setter
        private String domain;

        public IpDomain() {
        }

        public IpDomain(String ip, String domain) {
            this.ip = ip;
            this.domain = domain;
        }

        public String getMapping() {
            return ip + "    " + domain;
        }

        public static List<IpDomain> from(String line) {
            List<IpDomain> list = new ArrayList<>(2);
            line = line.trim();
            String[] fields = line.split(" ");
            for (int i = 1; i < fields.length; i++) {
                String ip = fields[0];
                list.add(new IpDomain(ip, fields[i]));
            }
            return list;
        }
    }

}
