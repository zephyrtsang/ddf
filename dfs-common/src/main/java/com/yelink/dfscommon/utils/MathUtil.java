package com.yelink.dfscommon.utils;


import org.apache.commons.lang3.StringUtils;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Stack;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @description: 数字处理工具类
 * @author: zengfu
 * @create: 2020-06-29 14:10
 **/
public class MathUtil {

    public static Pattern IS_NUMERIC = Pattern.compile("[0-9]*");

    /**
     * 正则匹配是否是数字
     */
    public static Pattern IS_NUMBER = Pattern.compile("^-?\\d+(\\.\\d+)?$");

    /**
     * double类型保留指定位数
     *
     * @param d
     * @param scale
     * @return
     */
    public static double round(double d, int scale) {
        BigDecimal b = new BigDecimal(d);
        return b.setScale(scale, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * 自动生成某个范围内Double类型的数
     *
     * @param min
     * @param max
     * @return
     */
    public static Double getRandom(int min, int max) {
        Double s = (Math.random() * (max - min + 1) + min);
        return s;
    }

    public static Integer getIntRandom(int min, int max) {
        Random random = new Random();
        int s = random.nextInt(max - min + 1) + min;
        return s;
    }

    /**
     * double类型保留指定位数
     *
     * @param d
     * @param scale
     * @return
     */
    public static float round(float d, int scale) {
        BigDecimal b = BigDecimal.valueOf(d);
        return b.setScale(scale, RoundingMode.HALF_UP).floatValue();
    }

    /**
     * double类型相除返回double
     *
     * @param a     被除数
     * @param b     除数
     * @param scale 保留几位小数
     * @return
     */
    public static Double divideDouble(double a, double b, int scale) {
        if (b == 0.00) {
            return 1.00;
        }
        BigDecimal result = BigDecimal.valueOf(a).divide(BigDecimal.valueOf(b),
                scale,
                RoundingMode.DOWN);
        return result.doubleValue();
    }

    /**
     * double类型相除返回double
     *
     * @param a     被除数
     * @param b     除数
     * @param scale 保留几位小数
     * @return
     */
    public static Double divideDouble(double a, double b, int scale, RoundingMode roundingMode) {
        BigDecimal result = BigDecimal.valueOf(a).divide(BigDecimal.valueOf(b),
                scale,
                roundingMode);
        return result.doubleValue();
    }

    /**
     * 判断字符串是否为数字
     *
     * @param
     * @return
     */
    public static boolean isNumeric(String str) {
        Pattern pattern = IS_NUMERIC;
        Matcher isNum = pattern.matcher(str);
        return isNum.matches();
    }

    /**
     * 提供精确的加法运算
     * 推荐使用add(Double v1, Double v2)方法
     *
     * @param v1 被加数
     * @param v2 加数
     * @return 两个参数的和
     */
    public static double add(Double v1, Double v2) {
        BigDecimal b1 = Objects.isNull(v1) ? BigDecimal.ZERO : BigDecimal.valueOf(v1);
        BigDecimal b2 = Objects.isNull(v2) ? BigDecimal.ZERO : BigDecimal.valueOf(v2);
        return b1.add(b2).doubleValue();
    }

    /**
     * 提供精确的减法运算
     *
     * @param v1 被减数
     * @param v2 减数
     * @return 两个参数的差
     */
    public static double sub(double v1, double v2) {
        BigDecimal b1 = BigDecimal.valueOf(v1);
        BigDecimal b2 = BigDecimal.valueOf(v2);
        return b1.subtract(b2).doubleValue();
    }

    /**
     * 是否是数字或小数
     *
     * @return boolean
     * @tags @return
     */
    public static boolean isNumber(String str) {
        if (StringUtils.isNotBlank(str)) {
            String reg = "\\d+(\\.\\d+)?";
            return str.matches(reg);
        }
        return false;
    }


    /**
     * 将浮点数转成字符串百分比：比如0.3转换为30%  0.355 转为 35.5%
     *
     * @param value
     * @return
     */
    public static String doubleToPercent(Double value) {
        if (value == null) {
            return "0%";
        }
        DecimalFormat df = new DecimalFormat("#.##%");
        return df.format(value);

    }

    /**
     * 两个Double类型的数相乘，已避免精度问题(保留2位数)
     *
     * @param a
     * @param b
     * @return
     */
    public static double mulToKeepTwoDecimalPlaces(double a, double b) {
        BigDecimal d1 = new BigDecimal(Double.toString(a));
        BigDecimal d2 = new BigDecimal(Double.toString(b));
        //保留2位数
        return d1.multiply(d2).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * 两个Double类型的数相乘，已避免精度问题(不保留小数)
     *
     * @param a
     * @param b
     * @return
     */
    public static double mul(double a, double b) {
        BigDecimal d1 = new BigDecimal(Double.toString(a));
        BigDecimal d2 = new BigDecimal(Double.toString(b));
        return d1.multiply(d2).doubleValue();
    }

    /**
     * 三个Double类型的数相乘，已避免精度问题
     *
     * @param a
     * @param b
     * @param c
     * @return
     */
    public static double mulDouble(double a, double b, double c) {
        BigDecimal d1 = new BigDecimal(Double.toString(a));
        BigDecimal d2 = new BigDecimal(Double.toString(b));
        BigDecimal d3 = new BigDecimal(Double.toString(c));
        //保留2位数
        return d1.multiply(d2).multiply(d3).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * 判断是否是数字、负数
     *
     * @param value
     * @return
     */
    public static boolean isNumberBy(String value) {
        Pattern pattern = IS_NUMBER;
        if (value == null) {
            return false;
        }
        return pattern.matcher(value).matches();
    }

    /**
     * 提供精确的比较运算
     */
    public static int compareTo(double v1, double v2) {
        BigDecimal b1 = BigDecimal.valueOf(v1);
        BigDecimal b2 = BigDecimal.valueOf(v2);
        return b1.compareTo(b2);
    }

    /**
     * 求list中位数
     *
     * @param numbers 集合
     * @return 中位数
     */
    public static double calculateMedian(List<Double> numbers) {
        double j = 0;
        //集合排序
        Collections.sort(numbers);
        int size = numbers.size();
        if (size % 2 == 1) {
            j = numbers.get((size - 1) / 2);
        } else {
            //加0.0是为了把int转成double类型，否则除以2会算错
            j = (numbers.get(size / 2 - 1) + numbers.get(size / 2) + 0.0) / 2;
        }
        return j;
    }

    /**
     * 四则运算
     *
     * @param exp 运算公式 , 例如  (1+2)*10
     * @return 运算结果
     */
    public static String mathAlgorithm(String exp) {
        List<String> list = Arrays.asList("+", "-", "*", "/", "(", ")");
        Stack<String> stack = new Stack<String>();
        try {
            // 第一步去除括号，即先计算括号里面的
            for (int i = 0; i < exp.length(); i++) {
                String character = String.valueOf(exp.charAt(i));
                if (character.equals(" ")) {
                    continue;
                }
                if (character.equals(")")) {
                    // 如果遇到右括号，把栈中的数据一个一个取出来放入另外一个栈中，直到遇见左括号
                    Stack<String> sb = new Stack();
                    while (!stack.isEmpty() && !stack.peek().equals("(")) {
                        sb.push(stack.pop());
                    }
                    // 删除栈中的左括号
                    stack.pop();
                    // 将括号里面的内容计算之后重新放入栈中
                    stack.push(calculate(sb));
                } else {
                    // 没有遇到右括号
                    if (stack.isEmpty()) {
                        stack.push(character);
                        continue;
                    }
                    if (list.contains(character)) {
                        // 如果是运算符或者左括号，直接入栈
                        stack.push(character);
                    } else {
                        // 如果是数字或者小数点，需要和之前入栈的数字拼接
                        if (list.contains(stack.peek())) {
                            // 如果上一个入栈的不是数字或者小数点，直接入栈
                            stack.push(character);
                        } else {
                            // 如果上一个入栈的是数字或者小数点，先出栈，再拼接，最后入栈
                            StringBuilder sb = new StringBuilder();
                            sb.append(stack.pop());
                            sb.append(character);
                            stack.push(sb.toString());
                        }
                    }
                }
            }
            // 计算最后的结果
            if (stack.size() == 1) {
                // 计算完括号里面的，如果栈中只剩下一个元素
                stack.pop();
            } else {
                // 计算完括号里面的，栈中还有多个元素，继续计算
                // 但是此时栈中的元素是正序排列的，需要变成倒序再计算
                Stack<String> last = new Stack<String>();
                while (!stack.isEmpty()) {
                    last.push(stack.pop());
                }
                calculate(last);
            }
            // jdk自带的方法计算，用于比较结果
            ScriptEngine se = new ScriptEngineManager().getEngineByName("JavaScript");
            return String.valueOf(se.eval(exp));
        } catch (Exception e) {
            // 运算异常都返回空，让程序走下去
            return null;
        }
    }

    /**
     * 计算不带括号的字符串，但是参数栈中的数据 是倒序的，因为栈的原理是先进后出
     */
    private static String calculate(Stack<String> exp) {
        ArrayList<String> arrayList = new ArrayList<String>();
        // 先算乘除法
        while (!exp.isEmpty()) {
            if ("*".equals(exp.peek()) || "/".equals(exp.peek())) {
                String fuhao = exp.pop();
                String number = exp.pop();
                String last = arrayList.remove(arrayList.size() - 1);
                if (fuhao.equals("*")) {
                    arrayList.add(new BigDecimal(last).multiply(new BigDecimal(number)).toString());
                } else {
                    arrayList.add(new BigDecimal(last).divide(new BigDecimal(number), 12, BigDecimal.ROUND_HALF_EVEN).toString());
                }
            } else {
                arrayList.add(exp.pop());
            }
        }
        // 再算加减法
        BigDecimal b = new BigDecimal(arrayList.remove(0));
        Iterator<String> iterator = arrayList.iterator();
        while (iterator.hasNext()) {
            String next = iterator.next();
            if (next.equals("+")) {
                b = b.add(new BigDecimal(iterator.next()));
            } else if (next.equals("-")) {
                b = b.subtract(new BigDecimal(iterator.next()));
            }
        }
        return b.toString();
    }
}
