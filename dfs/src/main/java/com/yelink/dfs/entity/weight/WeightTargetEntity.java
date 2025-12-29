package com.yelink.dfs.entity.weight;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @description: 称重记录实体类
 * @author: shuang
 * @time: 2022/7/14
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_weight_target")
public class WeightTargetEntity extends Model<WeightTargetEntity> {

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
    @ExcelProperty("生产工单")
    @TableField(value = "work_order_code")
    protected String workOrderCode;

    /**
     * 上料重量
     */
    @ExcelProperty("上料重量(kg)")
    @TableField(value = "feeding_weight_value")
    protected Double feedingWeightValue;

    /**
     * 下料重量
     */
    @ExcelProperty("产出重量(kg)")
    @TableField(value = "blank_weight_value")
    protected Double blankWeightValue;

    /**
     * 废料重量
     */
    @ExcelProperty("废料重量(kg)")
    @TableField(value = "waste_weight_value")
    protected Double wasteWeightValue;


    /**
     * 理论产出率
     */
    @ExcelProperty("理论产出率(%)")
    @TableField(value = "theory_output_rate")
    protected Double theoryOutputRate;

    /**
     * 实际产出率
     */
    @ExcelProperty("实际产出率(%)")
    @TableField(value = "actual_output_rate")
    protected Double actualOutputRate;

    /**
     * 产出达标率
     */
    @ExcelProperty("产出达标率(%)")
    @TableField(value = "output_compliance_rate")
    protected Double outputComplianceRate;


    /**
     * 理论废料率
     */
    @ExcelProperty("理论废料率(%)")
    @TableField(value = "theory_waste_rate")
    protected Double theoryWasteRate;

    /**
     * 实际废料率
     */
    @ExcelProperty("实际废料率(%)")
    @TableField(value = "actual_waste_rate")
    protected Double actualWasteRate;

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
