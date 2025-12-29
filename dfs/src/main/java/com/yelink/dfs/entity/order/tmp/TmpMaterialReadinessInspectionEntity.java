package com.yelink.dfs.entity.order.tmp;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @author xiong
 * @Date 2021-08-24 15:48
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_tmp_material_readiness_inspection")
public class TmpMaterialReadinessInspectionEntity extends Model<TmpMaterialReadinessInspectionEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单号
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 产品编码(工单绑定的成品)
     */
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 产品数量（工单的计划数量）
     */
    @TableField(value = "material_quantity")
    private Double materialQuantity;

    /**
     * 原料编号（成品绑定的bom原料）
     */
    @TableField(value = "raw_material_code")
    private String rawMaterialCode;


    /**
     * 原料类型
     */
    @TableField(value = "raw_material_type")
    private String rawMaterialType;

    /**
     * 当前库存（原料）
     */
    @TableField(value = "current_inventory")
    private Double currentInventory;

    /**
     * 倒扣后库存
     */
    @TableField(value = "deduct_inventory")
    private Double deductInventory;

    /**
     * 原料所需数量
     */
    @TableField(value = "raw_material_quantity")
    private Double rawMaterialQuantity;

    /**
     * 物料是否齐套
     */
    @TableField(exist = false)
    private Boolean materialIsComplete;
    /**
     * 物料齐套数量
     */
    @TableField(value = "material_complete_num")
    private Double materialCompleteNum;
    /**
     * 物料欠套数量
     */
    @TableField(exist = false)
    private Double materialOweNum;
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time")
    private Date updateTime;


    /**
     * 物料字段
     */
    @TableField(exist = false)
    private MaterialEntity materialFields;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
