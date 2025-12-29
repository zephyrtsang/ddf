package com.yelink.dfscommon.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shawn
 * @description: 数据类型转换公共类
 * @time 2021/5/27 11:43
 */
public class DataConversionUtil {

    private static Pattern humpPattern = Pattern.compile("[A-Z]");

    /**
     * 驼峰转下划线
     *
     * @param data
     * @return
     */
    public static String humpToUnderline(String data) {
        Matcher matcher = humpPattern.matcher(data);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(sb, "_" + matcher.group(0).toLowerCase());
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
