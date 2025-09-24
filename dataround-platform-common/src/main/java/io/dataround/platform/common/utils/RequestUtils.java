/*
 * Copyright (C) 2025 yuehan124@gmail.com
 *
 * This repository is licensed under the Dataround Open Source License
 */

package io.dataround.platform.common.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.server.reactive.ServerHttpRequest;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Request utility class for HTTP request processing
 * 
 * @author yuehan124@gmail.com
 * @since 2025-09-18
 */
public class RequestUtils {

    private static final String XML_HTTP_REQUEST = "XMLHttpRequest";

    public static String getDomain(HttpServletRequest request) {
        String host = request.getHeader("X-Forwarded-Host");
        if (host == null) {
            host = request.getServerName();
        } else if (host.contains(",")) {
            host = host.substring(0, host.indexOf(","));
        }
        if (host.contains(":")) {
            host = host.substring(0, host.indexOf(":"));
        }
        return host;
    }

    public static String getRemoteIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null) {
            ip = request.getRemoteAddr();
        } else if (ip.contains(",")) {
            ip = ip.substring(0, ip.indexOf(","));
        }
        return ip;
    }

    public static boolean isDefaultPort(HttpServletRequest request) {
        int port = getRequestPort(request);
        String schema = getRequestSchema(request);
        return (schema.equalsIgnoreCase("https") && port == 443)
                || (schema.equalsIgnoreCase("http") && port == 80);
    }

    public static int getRequestPort(HttpServletRequest request) {
        String port = request.getHeader("X-Forwarded-Port");
        if (port != null) {
            if (port.contains(",")) {
                port = port.substring(0, port.indexOf(","));
            }
            return Integer.parseInt(port);
        }
        return request.getServerPort();
    }

    // get original request schema
    public static String getRequestSchema(HttpServletRequest request) {
        String schema = request.getHeader("X-Forwarded-Proto");
        if (schema == null) {
            schema = request.getScheme();
        } else if (schema.contains(",")) {
            schema = schema.substring(0, schema.indexOf(","));
        }
        return schema;
    }

    public static String getLoginUrl(HttpServletRequest request) {
        StringBuilder builder = new StringBuilder();
        String schema = getRequestSchema(request);
        builder.append(schema).append("://").append(getDomain(request));
        if (!isDefaultPort(request)) {
            builder.append(":").append(getRequestPort(request));
        }
        StringBuilder redirectUrl = new StringBuilder(builder).append(request.getRequestURI());
        if (request.getQueryString() != null) {
            redirectUrl.append("?").append(request.getQueryString());
        }
        // redirect parameter must be encoded
        String encodedRedirectUrl = URLEncoder.encode(redirectUrl.toString(), StandardCharsets.UTF_8);
        builder.append(request.getContextPath()).append("/login?redirect=").append(encodedRedirectUrl);
        return builder.toString();
    }

    public static boolean isAjaxRequest(HttpServletRequest request) {
        return XML_HTTP_REQUEST.equalsIgnoreCase(request.getHeader("x-requested-with"));
    }

    public static boolean isAjaxRequest(ServerHttpRequest request) {
        return XML_HTTP_REQUEST.equalsIgnoreCase(request.getHeaders().getFirst("x-requested-with"));
    }
}
