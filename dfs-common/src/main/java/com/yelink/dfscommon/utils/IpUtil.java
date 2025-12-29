package com.yelink.dfscommon.utils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

import jakarta.servlet.http.HttpServletRequest;


/**
 * @Description: 获取IP地址
 * @Author: zengzhengfu
 * @Date: 2021/4/7
 */
@Data
@Slf4j
@ToString
@AllArgsConstructor
public class IpUtil {

    public static final String X_FORWARDED_FOR = "x-forwarded-for";
    public static final String UNKNOWN = "unknown";
    public static final String PROXY_CLIENT_IP = "Proxy-Client-IP";
    public static final String WL_PROXY_CLIENT_IP = "WL-Proxy-Client-IP";
    public static final String DOC = ",";

    public static String getRemoteIp(HttpServletRequest request) {
        String ip = null;
        try {
            ip = request.getHeader(X_FORWARDED_FOR);
            if (ip == null || ip.length() == 0 || UNKNOWN.equalsIgnoreCase(ip)) {
                ip = request.getHeader(PROXY_CLIENT_IP);
            }
            if (ip == null || ip.length() == 0 || UNKNOWN.equalsIgnoreCase(ip)) {
                ip = request.getHeader(WL_PROXY_CLIENT_IP);
            }
            if (ip == null || ip.length() == 0 || UNKNOWN.equalsIgnoreCase(ip)) {
                ip = request.getRemoteAddr();
            }
            final String[] arr = ip.split(DOC);
            for (final String str : arr) {
                if (!UNKNOWN.equalsIgnoreCase(str)) {
                    ip = str;
                    break;
                }
            }
        } catch (Exception e) {
            log.error("获取IP失败",e);
        }
        return ip;
    }
}
