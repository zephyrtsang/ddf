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
 * 报表api数据源查询参数(DfsManageSourceParam)实体类
 *
 * @author makejava
 * @since 2024-07-09 15:45:48
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_manage_source_param")
public class ManageSourceParamEntity extends Model<ManageSourceParamEntity> {
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 数据源编码
     */
    @TableField("source_code")
    private String sourceCode;
    /**
     * 字段编码
     */
    @TableField("param_code")
    private String paramCode;
    /**
     * 字段中文名
     */
    @TableField("param_name")
    private String paramName;
    /**
     * TableFieldTypeEnum
     * 字段类型,字符、日期
     */
    @TableField("param_type")
    private String paramType;
    /**
     * 日期类型查询，开始时间字段
     */
    @TableField("param_start_time_field")
    private String paramStartTimeField;
    /**
     * 日期类型查询，结束时间字段
     */
    @TableField("param_end_time_field")
    private String paramEndTimeField;
    /**
     * 可选值来源类型：api数据集:apiSource
     */
    @TableField("option_value_type")
    private String optionValueType;
    /**
     * 可选值
     * 如果可选值来源类型为apiSource,则该值为数据源编码
     */
    @TableField("option_value")
    private String optionValue;
    /**
     * 备注
     */
    @TableField("param_remark")
    private String paramRemark;
}
