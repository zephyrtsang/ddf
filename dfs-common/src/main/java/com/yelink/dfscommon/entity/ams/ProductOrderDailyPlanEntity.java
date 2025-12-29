package com.yelink.dfscommon.entity.ams;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.Date;

/**
 * @Description:  生产订单日计划
 * @Author: shuang
 * @Date: 2024/10/10
 * @Version:
 */
@EqualsAndHashCode(callSuper = true)
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductOrderDailyPlanEntity extends Model<ProductOrderDailyPlanEntity> {


    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;

    /**
     * 生产订单编号*
     */
    @TableField("product_order_number")
    private String productOrderNumber;


    /**
     * 订单计划类型  ProductOrderPlanTypeEnum
     */
    @TableField("plan_type")
    private String planType;

    /**
     * 关联工艺工序id
     */
    @TableField("craft_procedure_id")
    private Integer craftProcedureId;


    /**
     * 关联工艺id
     */
    @TableField("craft_id")
    private Integer craftId;

    /**
     * 关联工序id
     */
    @TableField("procedure_id")
    private Integer procedureId;

    /**
     * 关联工序名称
     */
    @TableField("procedure_name")
    private String procedureName;

    /**
     * 计划时间*
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField("time")
    private Date time;


    /**
     * 计划数量*
     */
    @TableField("plan_quantity")
    private Double planQuantity;

    /**
     * 完成数量*
     */
    @TableField("completed_quantity")
    private Double completedQuantity;


    /**
     * 创建者
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新者
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

}
