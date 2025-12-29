package com.yelink.dfs.entity.weight;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.controller.weight.constant.WeightTypeEnum;
import com.yelink.dfs.entity.weight.converter.WeightTypeEnumConverter;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @description: 称重记录实体类
 * @author: shuang
 * @time: 2022/7/14
 */
@Data
@Builder
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_weight_record")
public class WeightRecordEntity extends Model<WeightRecordEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @ExcelIgnore
    @TableId(value = "id", type = IdType.AUTO)
    protected Integer id;

    /**
     * 生产工单编号
     */
    @ExcelProperty(value = "生产工单")
    @NotNull(message = "工单编号不能为空")
    @TableField(value = "work_order_code")
    protected String workOrderCode;

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编码")
    @NotNull(message = "物料编码不能为空")
    @TableField(value = "material_code")
    protected String materialCode;

    /**
     * 物料名称
     */
    @ExcelProperty(value = "物料名称")
    @NotNull(message = "物料名称不能为空")
    @TableField(value = "material_name")
    protected String materialName;

    /**
     * 物料批次号
     */
    @ExcelProperty(value = "物料批次号")
    @TableField(value = "batch_code")
    protected String batchCode;


    /**
     * 上报类型(上料、下料、废料)
     */
    @ExcelProperty(value = "上报类型", converter = WeightTypeEnumConverter.class)
    @ExcelIgnore
    @NotNull(message = "上报类型不能为空")
    @TableField(value = "weight_type")
    protected WeightTypeEnum weightType;

    /**
     * 重量
     */
    @ExcelProperty(value = "上报重量(kg)")
    @NotNull(message = "重量不能为空")
    @TableField(value = "weight_value")
    protected Double weightValue;

    /**
     * 上报人/操作人
     */
    @ExcelIgnore
    @TableField(value = "operator")
    protected String operator;

    /**
     * 上报时间
     */
    @ExcelProperty(value = "上报时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "operator_time")
    protected Date operatorTime;

    /**
     * 创建人
     */
    @ExcelIgnore
    @TableField(value = "create_by")
    protected String createBy;

    /**
     * 修改人
     */
    @ExcelIgnore
    @TableField(value = "update_by")
    protected String updateBy;

    /**
     * 创建时间
     */
    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    protected Date createTime;

    /**
     * 修改时间
     */
    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    protected Date updateTime;


    @Override
    public Serializable pkVal() {
        return this.id;
    }
}
