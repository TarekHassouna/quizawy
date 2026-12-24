package com.quizawy.grading.util;

import jakarta.servlet.http.HttpServletRequest;
import java.net.InetAddress;

public final class IpResolver {

    private IpResolver() {
    }

    public static String resolve(HttpServletRequest request) {
        if (request == null) {
            return resolveLocalIpv4();
        }
        String customIp = request.getHeader("X-Client-IP");
        if (customIp != null && !customIp.isBlank()) {
            return normalize(customIp.trim());
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return normalize(forwarded.split(",")[0].trim());
        }
        return normalize(request.getRemoteAddr());
    }

    public static String normalize(String ip) {
        if (ip == null || ip.isBlank()
                || "0:0:0:0:0:0:0:1".equals(ip)
                || "::1".equals(ip)
                || "127.0.0.1".equals(ip)) {
            return resolveLocalIpv4();
        }
        return ip;
    }

    private static String resolveLocalIpv4() {
        try {
            String host = InetAddress.getLocalHost().getHostAddress();
            if (host != null && !host.isBlank() && !host.contains(":")) {
                return host;
            }
        } catch (Exception ignored) {
        }
        return "127.0.0.1";
    }
}
