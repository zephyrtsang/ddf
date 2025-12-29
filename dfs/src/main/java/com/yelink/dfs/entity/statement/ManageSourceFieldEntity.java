package com.yelink.dfs.entity.statement;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 报表数据源字段表(DfsManageSourceField)实体类
 *
 * @author makejava
 * @since 2024-07-09 15:45:47
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_manage_source_field")
public class ManageSourceFieldEntity extends Model<ManageSourceFieldEntity> {
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 数据源编码
     */
    @TableField("source_code")
    private String sourceCode;
    /**
     * 所属数据库
     */
    @TableField("table_schema")
    private String tableSchema;
    /**
     * 所属表名
     */
    @TableField("table_name")
    private String tableName;
    /**
     * 字段编码
     */
    @TableField("field_code")
    private String fieldCode;
    /**
     * 字段中文名
     */
    @TableField("field_name")
    private String fieldName;
    /**
     * TableFieldTypeEnum
     * 字段类型
     */
    @TableField("field_type")
    private String fieldType;
    /**
     * 字段长度
     */
    @TableField("field_length")
    private Integer fieldLength;
    /**
     * 小数点
     */
    @TableField("field_point")
    private Integer fieldPoint;
    /**
     * 默认值
     */
    @TableField("field_default_value")
    private String fieldDefaultValue;
    /**
     * 字段注释
     */
    @TableField("field_remark")
    private String fieldRemark;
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
}
