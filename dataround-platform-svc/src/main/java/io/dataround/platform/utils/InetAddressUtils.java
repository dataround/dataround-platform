/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.utils;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

/**
 * Utility class
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
public class InetAddressUtils {

    public static String getLocalIpAddress() {
        List<String> ipv4List = new ArrayList<>(4);
        // if no ipv4, and then using ipv6
        List<String> ipv6List = new ArrayList<>(2);
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface network = interfaces.nextElement();
                if (network.isVirtual() || !network.isUp() || network.isLoopback() || network.getName().startsWith("docker")) {
                    continue;
                } else {
                    Enumeration<InetAddress> addresses = network.getInetAddresses();
                    while (addresses.hasMoreElements()) {
                        InetAddress address = addresses.nextElement();
                        // LinkLocalAddress: ipv6 address, range is fe80::/10
                        if (address.isLoopbackAddress() || address.isLinkLocalAddress()) {
                            continue;
                        }
                        if (address instanceof Inet4Address) {
                            ipv4List.add(address.getHostAddress());
                        } else if (address instanceof Inet6Address) {
                            ipv6List.add(address.getHostAddress());
                        }
                    }
                }
            }
        } catch (SocketException e) {
            throw new RuntimeException(e);
        }
        // return
        if (!ipv4List.isEmpty()) {
            return ipv4List.get(0);
        } else if (!ipv6List.isEmpty()) {
            return ipv6List.get(0);
        } else {
            throw new RuntimeException("retrieve mydp-manager host's ip error");
        }
    }

    public static void main(String[] args) {
        String ipstr = getLocalIpAddress();
        System.out.println(ipstr);
    }
}
