package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;


/**
 * @Description: 工单生产基本单元产量表
 * @Author: zengzhengfu
 * @Date: 2025/3/25
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_work_order_basic_unit_count")
public class WorkOrderBasicUnitCountEntity extends Model<WorkOrderBasicUnitCountEntity> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @Schema(description = "主键id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 生产基本单元类型
     */
    @Schema(description = "生产基本单元类型")
    @TableField(value = "production_basic_unit_type")
    private String productionBasicUnitType;

    /**
     * 生产基本单元id
     */
    @Schema(description = "生产基本单元id")
    @TableField(value = "production_basic_unit_id")
    private Integer productionBasicUnitId;

    /**
     * 是否主资源
     */
    @Schema(description = "是否主资源")
    @TableField(value = "is_main")
    private Boolean isMain;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 已检查数量
     */
    @Schema(description = "已检查数量")
    @TableField(value = "count")
    private Double count;

    /**
     * 不合格数量
     */
    @Schema(description = "不合格数量")
    @TableField(value = "unqualified")
    private Double unqualified;

    /**
     * 返修良品数
     */
    @Schema(description = "返修良品数")
    @TableField(value = "repair_qualified_number")
    private Double repairQualifiedNumber;

    /**
     * 投入数
     */
    @Schema(description = "投入数")
    @TableField(value = "input")
    private Double input;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    private Date updateTime;

}
