package com.yelink.dfs.entity.common.config;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.yelink.dfscommon.constant.dfs.config.OperationObjectConstant;
import com.yelink.dfscommon.constant.dfs.config.OperationTypeConstant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2022/9/21 10:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_common_config")
@JsonIgnoreProperties({"id","propertyKey","propertyValue","description"})
public class CommonConfigEntity extends Model<CommonConfigEntity> {
    private static final long serialVersionUID = -21826529711375534L;

    @TableId("id")
    private Integer id;

    /**
     * {@link OperationObjectConstant}
     * 操作对象,如:销售订单、生产订单
     */
    @TableField("operation_object")
    protected String operationObject;

    /**
     * {@link OperationObjectConstant}
     * 目标对象,如:销售订单、生产订单
     */
    @TableField("target_object")
    protected String targetObject;

    /**
     * {@link OperationTypeConstant}
     * 操作方式,这个配置用来干什么
     */
    @TableField("operation_type")
    protected String operationType;

    /**
     * 属性key值,配置项
     */
    @TableField("property_key")
    private String propertyKey;

    /**
     * key配置的value值
     */
    @TableField("property_value")
    private String propertyValue;

    /**
     * 描述
     */
    @TableField("description")
    private String description;

}
