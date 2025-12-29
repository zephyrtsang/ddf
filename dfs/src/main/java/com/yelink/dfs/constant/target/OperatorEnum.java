package com.yelink.dfs.constant.target;

import com.yelink.dfscommon.entity.CommonEnumInterface;
import lombok.Getter;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 运算符枚举
 * @author idea
 */
public enum OperatorEnum implements CommonEnumInterface {

    /**
     * 大于
     */
    GT(">"),
    /**
     * 大于等于
     */
    GE(">="),
    /**
     * 小于
     */
    LT("<"),
    /**
     * 小于等于
     */
    LE("<="),
    /**
     * 不等于
     */
    NE("!="),
    /**
     * 等于
     */
    EQ("=="),
    ;
    @Getter
    private final String name;

    OperatorEnum(String name) {
        this.name = name;
    }

    @Override
    public Object getCode() {
        return name();
    }

    private static final Set<OperatorEnum> NOT_STRING_SET =  Stream.of(GT, GE, LT, LE).collect(Collectors.toSet());

    /**
     * 不是字符串使用的操作符
     * @param operator 操作符
     * @return bol
     */
    public static boolean notStringOperator(OperatorEnum operator) {
        return NOT_STRING_SET.contains(operator);
    }
}
