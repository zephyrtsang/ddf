package com.yelink.dfscommon.utils;

import org.apache.commons.lang3.StringUtils;

/**
 * @author yangyang
 * @Description 字符串工具类
 * @Date 2021/12/18 16:38
 */
public class StringJudgmentUtil {

    /**
     * 判断字符串是否为数值(把字符串转换成Float或者Double，然后捕捉NumberFormatException错误，如果有错误，就说明不是一个数值，如果没有错误，就说明就是一个数值)
     * @param str
     * @return
     */
    public static boolean isFloat(String str){
        if(StringUtils.isBlank(str)){
            return false;
        }
        try{
            Float.parseFloat(str);
            return true;
        }
        catch(NumberFormatException e) {
            return false;
        }
    }


    /**
     * 判定输入的是否是汉字
     *
     * @param c
     *      被校验的字符
     * @return true代表是汉字
     */
    public static boolean isChinese(char c) {
        Character.UnicodeBlock ub = Character.UnicodeBlock.of(c);
        if (ub == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                || ub == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS
                || ub == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A
                || ub == Character.UnicodeBlock.GENERAL_PUNCTUATION
                || ub == Character.UnicodeBlock.CJK_SYMBOLS_AND_PUNCTUATION
                || ub == Character.UnicodeBlock.HALFWIDTH_AND_FULLWIDTH_FORMS) {
            return true;
        }
        return false;
    }
}
