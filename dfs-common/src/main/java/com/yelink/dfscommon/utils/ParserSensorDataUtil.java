package com.yelink.dfscommon.utils;


import lombok.extern.slf4j.Slf4j;

import java.util.regex.Pattern;

/**
 * 转换或生成工具类
 *
 * @author shuang
 */

@Slf4j
public class ParserSensorDataUtil {

    private static final Pattern pattern = Pattern.compile("[0,1]*");

    public static String bytesToHexString(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return "";
        }
        StringBuffer stringBuffer = new StringBuffer();
        for (int i = 0; i < bytes.length; i++) {
            stringBuffer.append(String.format(" %02X", bytes[i]));
        }
        return stringBuffer.toString();
    }

    /**
     * 16进制表示的字符串转换为字节数组
     *
     * @param hexString 16进制表示的字符串
     * @return byte[] 字节数组
     */
    public static byte[] hexStringToByteArray(String hexString) {
        hexString = hexString.replaceAll(" ", "");
        int len = hexString.length();
        byte[] bytes = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            // 两位一组，表示一个字节,把这样表示的16进制字符串，还原成一个字节
            bytes[i / 2] = (byte) ((Character.digit(hexString.charAt(i), 16) << 4) + Character
                    .digit(hexString.charAt(i + 1), 16));
        }
        return bytes;
    }

    /**
     * 二进制字符串转十六进制字符串
     *
     * @param binString
     * @return
     */
    public static String binStringToHexString(String binString) {

        if (pattern.matcher(binString).matches()) {
            return Long.toHexString(Long.parseLong(binString, 2));
        }
        return null;
    }

    /**
     * 根据描述字符串生成的唯一数字
     *
     * @param strUri
     * @return
     */
    public static long ELFHash(String strUri) {
        long hash = 0;
        long x = 0;
        for (int i = 0; i < strUri.length(); i++) {
            hash = (hash << 4) + strUri.charAt(i);
            if ((x = hash & 0xF0000000L) != 0) {
                hash ^= (x >> 24);
                hash &= ~x;
            }
        }
        return (hash & 0x7FFFFFFF);
    }
}
