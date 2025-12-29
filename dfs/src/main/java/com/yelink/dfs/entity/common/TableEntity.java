package com.yelink.dfs.entity.common;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.constant.common.config.TableColumnDefineEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Optional;

/**
 * @description: 表设计定义对象
 * @author: zengfu
 * @create: 2020-06-13 10:41
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@TableName("dfs_table_config")
public class TableEntity extends Model<TableEntity> {

    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 数据库
     */
    @TableField(value = "table_schema")
    private String tableSchema;

    /**
     * 表名
     */
    @TableField(value = "table_name")
    private String tableName;

    /**
     * 表注释
     */
    @TableField(value = "table_remark")
    private String tableRemark;

    /**
     * 字段编码
     */
    @TableField(value = "field_code")
    private String fieldCode;

    /**
     * 字段中文名
     */
    @TableField(value = "field_name")
    private String fieldName;

    /**
     * TableFieldTypeEnum
     * 字段类型
     */
    @TableField(value = "field_type")
    private String fieldType;

    /**
     * 字段长度
     */
    @TableField(value = "field_length")
    private Integer fieldLength;

    /**
     * 小数点
     */
    @TableField(value = "field_point")
    private Integer fieldPoint;

    /**
     * 字段默认值
     */
    @TableField(value = "field_default_value")
    private String fieldDefaultValue;

    /**
     * 字段备注
     */
    @TableField(value = "field_remark")
    private String fieldRemark;

    /**
     * 外部映射字段
     */
    @TableField(value = "field_mapping", insertStrategy = FieldStrategy.NOT_NULL)
    private String fieldMapping;

    /**
     * 输入框类型
     */
    @TableField(value = "input_type")
    private String inputType;

    /**
     * 可选值来源类型，api接口、table表字段
     */
    @TableField(value = "option_values_type")
    private String optionValuesType;

    /**
     * 全选值
     */
    @TableField(value = "all_option")
    private String allOption;

    /**
     * 字段定义
     */
    @TableField(value = "field_define")
    private TableColumnDefineEnum fieldDefine;


    public String getFieldDefineName() {
        return Optional.ofNullable(fieldDefine).map(TableColumnDefineEnum::getName).orElse(null);
    }
    public String buildUniCode() {
        return this.tableSchema + ": " + this.tableName + ": " + this.fieldCode;
    }
}
