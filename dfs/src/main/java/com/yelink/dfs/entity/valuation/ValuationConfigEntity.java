package com.yelink.dfs.entity.valuation;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.valuation.ValuationCalMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigMethodEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigStateEnum;
import com.yelink.dfs.constant.valuation.ValuationConfigTypeEnum;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author idea
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_valuation_config")
public class ValuationConfigEntity extends Model<ValuationConfigEntity> {

    @TableId(value = "id", type = IdType.AUTO)
    @OpLogField(name = "配置id", isKey = true)
    private Integer id;

    /**
     * 物料编码
     */
    @TableField(value = "material_code", updateStrategy = FieldStrategy.ALWAYS)
    @OpLogField(name = "物料编码")
    private String materialCode;

    /**
     * 工艺工序id
     */
    @TableField(value = "craft_procedure_id", updateStrategy = FieldStrategy.ALWAYS)
    @OpLogField(name = "工艺工序id")
    private Integer craftProcedureId;

    /**
     * @see ValuationConfigTypeEnum
     * 计价类型
     */
    @TableField(value = "valuation_type")
    @OpLogField(name = "计价类型", enumClass = ValuationConfigTypeEnum.class)
    private String valuationType;

    /**
     * @see ValuationConfigMethodEnum
     * 计价方式
     */
    @TableField(value = "valuation_method")
    @OpLogField(name = "计价方式", enumClass = ValuationConfigMethodEnum.class)
    private String valuationMethod;

    /**
     * 计算方式
     */
    @TableField(value = "cal_method")
    private ValuationCalMethodEnum calMethod;

    /**
     * 单价: 元/件  或 元/h
     */
    @TableField(value = "unit_price")
    @OpLogField(name = "单价")
    private BigDecimal unitPrice;

    /**
     * @see ValuationConfigStateEnum
     * 配置状态:
     */
    @TableField(value = "state")
    @OpLogField(name = "状态", enumClass = ValuationConfigStateEnum.class)
    private Integer state;

    /**
     * 备注
     */
    @TableField(value = "remark")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 自定义名称
     */
    @TableField(value = "customize_name")
    @OpLogField(name = "方案名称")
    private String customizeName;

    @TableField(value = "extend_field_one")
    @OpLogField(name = "扩展字段1")
    private String extendFieldOne;

    @TableField(value = "extend_field_two")
    @OpLogField(name = "扩展字段2")
    private String extendFieldTwo;

    @TableField(value = "extend_field_three")
    @OpLogField(name = "扩展字段3")
    private String extendFieldThree;

}
