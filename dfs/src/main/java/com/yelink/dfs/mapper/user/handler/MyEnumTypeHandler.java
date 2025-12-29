package com.yelink.dfs.mapper.user.handler;

import com.yelink.dfscommon.constant.dfs.EnabledEnum;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;
import org.apache.ibatis.type.TypeHandler;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @description: mysql数据库中mybatis枚举类型映射处理类
 * @author: shuang
 * @time: 2020/3/30
 */
@MappedTypes(value = {EnabledEnum.class})
public class MyEnumTypeHandler implements TypeHandler<EnabledEnum> {

    public MyEnumTypeHandler() {

    }

    /**
     * 用于定义设置参数时，该如何把Java类型的参数转换为对应的数据库类型；
     *
     * @param ps
     * @param i
     * @param parameter
     * @param jdbcType
     * @throws SQLException
     */
    @Override
    public void setParameter(PreparedStatement ps, int i, EnabledEnum parameter, JdbcType jdbcType) throws SQLException {
        if (jdbcType == null) {
            ps.setString(i, parameter.getCode());
        } else {
            ps.setObject(i, parameter.name(), jdbcType.TYPE_CODE);
        }
    }


    /**
     * 用于定义通过字段索引获取字段数据时，如何把数据库类型转换为对应的Java类型；
     *
     * @param rs
     * @param columnIndex
     * @return
     * @throws SQLException
     */
    @Override
    public EnabledEnum getResult(ResultSet rs, int columnIndex) throws SQLException {
        return EnabledEnum.codeFind(rs.getString(columnIndex));
    }

    /**
     * 用于定义通过字段名称获取字段数据时，如何把数据库类型转换为对应的Java类型；
     *
     * @param rs
     * @param columnName
     * @return
     * @throws SQLException
     */
    @Override
    public EnabledEnum getResult(ResultSet rs, String columnName) throws SQLException {
        return EnabledEnum.codeFind(rs.getString(columnName));
    }

    /**
     * 用定义调用存储过程后，如何把数据库类型转换为对应的Java类型。
     *
     * @param cs
     * @param columnIndex
     * @return
     * @throws SQLException
     */
    @Override
    public EnabledEnum getResult(CallableStatement cs, int columnIndex) throws SQLException {
        return EnabledEnum.codeFind(cs.getString(columnIndex));
    }


}
