package com.yelink.dfs.entity.order;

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
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangxiaocheng
 * @Date 2021-06-08 16:20
 * 以工单、日期（天）、工位、班次为维度
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_work_order_count")
public class RecordWorkOrderCountEntity extends Model<RecordWorkOrderCountEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单号
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 工单名称
     */
    @TableField(value = "work_order_name")
    private String workOrderName;

    /**
     * 工位号
     */
    @TableField(value = "fid")
    private Integer fid;
    /**
     * 工位名称
     */
    @TableField(exist = false)
    private String fname;

    /**
     * 记录日期
     */
    @TableField(value = "record_date")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 实际计划数量
     */
    @TableField(value = "actual_quantity")
    private Integer actualQuantity;

    /**
     * 已检查数量
     */
    @TableField(value = "checked_quantity")
    private Integer checkedQuantity;

    /**
     * 不良品数量
     */
    @TableField(value = "defective_quantity")
    private Integer defectiveQuantity;

    /**
     * 通过率:(已检查数量-不良品数量)/已检查数量
     */
    @TableField(value = "pass_rate")
    private Double passRate;
    /**
     * 班次类型
     */
    @TableField(value = "shift_type")
    private String shiftType;
    /**
     * 产线Id
     */
    @TableField(value = "line_id")
    private Integer lineId;
    /**
     * 产线Id
     */
    @TableField(exist = false)
    private String lineName;

    /**
     * 产品编号
     */
    @TableField(value = "material_code")
    private String materialCode;


    /**
     * 不良数量(当前工位下对应的工单的不良数量之和)
     */
    @TableField(exist = false)
    private Integer defectiveQuantitySum;


    /**
     * 完成数量(工单)
     */
    @TableField(exist = false)
    private Integer finishQuantity;

    /**
     * 良品数
     */
    @TableField(value = "qualified_number")
    private Integer qualifiedNumber;
    /**
     * 直通率
     */
    @TableField(value = "direct_rate")
    private Double directRate;
    /**
     * 总不良率
     */
    @TableField(value = "defective_rate")
    private Double defectiveRate;
    /**
     * 返修良品数
     */
    @TableField(value = "repair_qualified_number")
    private Integer repairQualifiedNumber;
    /**
     * 最终良品数
     */
    @TableField(value = "final_qualified_number")
    private Integer finalQualifiedNumber;
    /**
     * 最终良率
     */
    @TableField(value = "final_qualified_rate")
    private Double finalQualifiedRate;


    /**
     * CreateBy
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * CreateDate
     */
    @TableField(value = "create_date")
    private Date createDate;

    /**
     * UpdateBy
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * UpdateDate
     */
    @TableField(value = "update_date")
    private Date updateDate;

    /**
     * 每日维修数量
     */
    @TableField(value = "maintain_quantity")
    private Integer maintainQuantity;

    /**
     * 维修数量(当前工位下对应的工单的维修数量之和)
     */
    @TableField(exist = false)
    private Integer maintainQuantitySum;

    /**
     * 物料字段
     */
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 订单号，用逗号隔开
     */
    @TableField(exist = false)
    private String productOrderNumber;

    /**
     * 销售订单号，用逗号隔开
     */
    @TableField(exist = false)
    private String saleOrderNumber;
    /**
     * 工单号ID
     */
    @TableField(exist = false)
    private Integer workOrderId;

    /**
     * 工单状态
     */
    @TableField(exist = false)
    private Integer workOrderState;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
