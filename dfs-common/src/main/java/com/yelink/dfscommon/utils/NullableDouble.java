package com.yelink.dfscommon.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.Function;

/**
 * @author idea
 */
public class NullableDouble {
    private BigDecimal v;

    public static NullableDouble of(Number initVal) {
        NullableDouble r = new NullableDouble();
        r.v = initVal == null? null : new BigDecimal(initVal.toString());
        return r;
    }
    public static NullableDouble of(BigDecimal initVal) {
        NullableDouble r = new NullableDouble();
        r.v = initVal;
        return r;
    }
    private NullableDouble map(Function<BigDecimal, NullableDouble> fn, Number val) {
        if(v == null || val == null) {
            v = null;
            return this;
        }else {
            return fn.apply(new BigDecimal(val.toString()));
        }
    }
    /**
     * 加法运算
     * @param val 加数
     */
    public NullableDouble add(Number val) {
        return map(this::add, val);
    }
    /**
     * 加法运算
     * @param val 加数
     */
    public NullableDouble add(BigDecimal val) {
        if(v == null || val == null) {
            v = null;
        }else {
            v = v.add(val);
        }
        return this;
    }
    /**
     * 减法运算
     * @param val 减数
     */
    public NullableDouble sub(Number val) {
        return map(this::sub, val);
    }
    /**
     * 减法运算
     * @param val 减数
     */
    public NullableDouble sub(BigDecimal val) {
        if(v == null || val == null) {
            v = null;
        }else {
            v = v.subtract(val);
        }
        return this;
    }

    /**
     * 乘法运算
     * @param val 乘数
     */
    public NullableDouble mul(Number val) {
        return map(this::mul, val);
    }
    /**
     * 乘法运算
     * @param val 乘数
     */
    public NullableDouble mul(BigDecimal val) {
        if(v == null || val == null) {
            v = null;
        }else {
            v = v.multiply(val);
        }
        return this;
    }

    /**
     * 除法运算
     * @param val 除数
     */
    public NullableDouble div(Number val) {
        return map(this::div, val);
    }
    /**
     * 除法运算
     * @param val 除数
     */
    public NullableDouble div(BigDecimal val) {
        if(v == null || val == null || val.compareTo(BigDecimal.ZERO) == 0) {
            v = null;
        }else {
            // 默认4位小数
            v = v.divide(val, 4, RoundingMode.HALF_UP);
        }
        return this;
    }

    /**
     * 下限
     * @param val 比较值
     */
    public NullableDouble lower(BigDecimal val) {
        if(v == null || val == null) {
            v = null;
        }else {
            v = v.max(val);
        }
        return this;
    }
    /**
     * 下限
     * @param val 比较值
     */
    public NullableDouble lower(Number val) {
        return map(this::lower, val);
    }

    /**
     * 上限
     * @param val 比较值
     */
    public NullableDouble upper(BigDecimal val) {
        if(v == null || val == null) {
            v = null;
        }else {
            v =v.min(val);
        }
        return this;
    }
    /**
     * 上限
     * @param val 比较值
     */
    public NullableDouble upper(Number val) {
        return map(this::upper, val);
    }

    public Double cal() {
        return v == null? null : v.doubleValue();
    }
    public double cal(double defaultValue) {
        return v == null? defaultValue : v.doubleValue();
    }

    public BigDecimal value() {
        return v;
    }
    public BigDecimal value(BigDecimal defaultValue) {
        return v == null? defaultValue : v;
    }

    public NullableDouble scale(int scale) {
        if(v != null) {
            v =  v.setScale(scale, RoundingMode.HALF_UP);
        }
        return this;
    }
}
