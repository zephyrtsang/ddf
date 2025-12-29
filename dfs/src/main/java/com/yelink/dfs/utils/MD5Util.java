package com.yelink.dfs.utils;

import lombok.extern.slf4j.Slf4j;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Objects;

/**
 * @description: md5加密
 * @author: ye
 * @time: 2022/7/6
 */
@Slf4j
public class MD5Util {
    
    /**
     * MD5算法，默认固定长度是 128bit 即 32个16进制位
     * String origin ：需要进行MD5计算的字符串
     *
     * @param origin
     * @return
     */
    public static String getMD5(String origin) {
        if (Objects.nonNull(origin)) {
            try {
                // 1.创建MessageDigest对象
                MessageDigest md = MessageDigest.getInstance("MD5");
                // 2.向MessageDigest传送要计算的数据并计算摘要;传入的数据需要转化为指定编码的字节数组
                byte[] digest = md.digest(origin.getBytes(StandardCharsets.UTF_8));
                // 3.将字节数组转换为16进制位
                return new BigInteger(1, digest).toString(16);
            } catch (Exception e) {
                log.error("MD5加密异常", e);
            }
        }
        return null;
    }
}