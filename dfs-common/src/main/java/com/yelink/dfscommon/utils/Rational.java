package com.yelink.dfscommon.utils;

import lombok.Data;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;


/**
 * @Description: 分数运算工具类
 * @Author: zhuangweiqin
 * @Date: 2021/4/7
 */
@Data
@Slf4j
@ToString
public class Rational extends Number implements Comparable {

    /**
     * 定义私有型分子
     */
    private double numerator = 1;

    /**
     * 定义私有性分母
     */
    private double denominator = 1;

    public Rational() {
        this(1.0, 1.0);
    }

    public Rational(Double numerator, Double denominator) {
        // 兼容旧场景，防止换算时报错
        numerator = numerator == null ? 0.0 : numerator;
        // 分母为0或者null都要赋值为1，防止除0错误
        denominator = denominator == null ? 1.0 : denominator;
        if (denominator == 0) {
            denominator = 1.0;
        }
        long gcd = gcd(numerator, denominator);
        this.numerator = ((denominator > 0) ? 1 : -1) * numerator / gcd;
        this.denominator = Math.abs(denominator) / gcd;
    }

    public Rational(double numerator) {
        long gcd = gcd(numerator, denominator);
        this.numerator = ((denominator > 0) ? 1 : -1) * numerator / gcd;
        this.denominator = Math.abs(denominator) / gcd;
    }

    private long gcd(double n, double d) {
        if (d == 0) {
            d = 1;
        }
        double n1 = Math.abs(n);
        double n2 = Math.abs(d);
        int gcd = 1;

        for (int k = 1; k <= n1 && k <= n2; k++) {
            if (n1 % k == 0 && n2 % k == 0) {
                gcd = k;
            }
        }

        return gcd;
    }

    public double getNumerator() {
        return numerator;
    }

    public double getDenominator() {
        if (denominator == 0) {
            denominator = 1;
        }
        return denominator;
    }

    /**
     * 分数的加法
     */
    public Rational add(Rational secondRational) {
        if (this.denominator == 0) {
            this.denominator = 1;
        }
        double resultNumerator = this.numerator * secondRational.denominator + secondRational.numerator * this.denominator;
        double resultDenominator = this.denominator * secondRational.denominator;
        return new Rational(resultNumerator, resultDenominator);
    }

    /**
     * 分数的减法
     */
    public Rational subtract(Rational secondRational) {
        if (this.denominator == 0) {
            this.denominator = 1;
        }
        double resultNumerator = this.numerator * secondRational.denominator - secondRational.numerator * this.denominator;
        double resultDenominator = this.denominator * secondRational.denominator;
        return new Rational(resultNumerator, resultDenominator);
    }

    /**
     * 分数乘法
     */
    public Rational mulitiply(Rational secondRational) {
        if (this.denominator == 0) {
            this.denominator = 1;
        }
        double resultNumerator = this.numerator * secondRational.numerator;
        double resultDenominator = this.denominator * secondRational.denominator;
        return new Rational(resultNumerator, resultDenominator);

    }

    /**
     * 分数除法
     */
    public Rational divide(Rational secondRational) {
        if (secondRational.numerator == 0.0) {
            throw new IllegalArgumentException("分母不能除于0");
        }
        double resultNumerator = this.numerator * secondRational.denominator;
        double resultDenominator = this.denominator * secondRational.numerator;
        return new Rational(resultNumerator, resultDenominator);
    }

    @Override
    public String toString() {
        if (denominator == 1) {
            return numerator + "";
        } else {
            return numerator + "/" + denominator;
        }

    }

    @Override
    public boolean equals(Object parm1) {
        return (this.subtract((Rational) (parm1))).getNumerator() == 0;
    }

    @Override
    public int compareTo(Object o) {
        if ((this.subtract((Rational) o)).getNumerator() > 0) {
            return 1;
        } else if ((this.subtract((Rational) o)).getNumerator() > 0) {
            return -1;
        } else {
            return 0;
        }

    }

    @Override
    public double doubleValue() {
        if (denominator == 0) {
            denominator = 1;
        }
        return numerator / denominator;
    }

    @Override
    public float floatValue() {
        return (float) doubleValue();
    }

    @Override
    public int intValue() {
        return (int) doubleValue();
    }

    @Override
    public long longValue() {
        return (long) doubleValue();
    }
}
