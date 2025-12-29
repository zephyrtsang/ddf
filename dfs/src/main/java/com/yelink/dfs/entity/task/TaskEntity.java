package com.yelink.dfs.entity.task;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.task.vo.TaskUserVO;
import com.yelink.dfscommon.constant.Constant;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;


/**
 * @Description: 任务
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_task")
public class TaskEntity extends Model<TaskEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "任务id")
    @TableId(value = "task_id", type = IdType.AUTO)
    private Integer taskId;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    @TableField(value = "order_category")
    private String orderCategory;

    /**
     * 单据类型名称
     */
    @Schema(description = "单据类型名称")
    @TableField(exist = false)
    private String orderCategoryName;

    /**
     * 单据编码
     */
    @Schema(description = "单据编码")
    @TableField(value = "order_number")
    private String orderNumber;

    /**
     * 单据表主键： 冗余信息，用于前端小程序跳转详情
     */
    @Schema(description = "单据表主键")
    @TableField(value = "order_id")
    private String orderId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    @Schema(description = "物料名称")
    @TableField(exist = false)
    private String materialName;

    /**
     * 物料行
     */
    @Schema(description = "物料行Id")
    @TableField(value = "material_line_id")
    private Long materialLineId;

    /**
     * 上游单据类型
     */
    @Schema(description = "上游单据类型")
    @TableField(value = "upstream_order_category")
    private String upstreamOrderCategory;

    /**
     * 上游单据编码
     */
    @Schema(description = "上游单据编码")
    @TableField(value = "upstream_order_number")
    private String upstreamOrderNumber;

    /**
     * 上游物料行
     */
    @Schema(description = "上游物料行Id")
    @TableField(value = "upstream_material_line_id")
    private Long upstreamMaterialLineId;

//    /**
//     * 任务组类型
//     */
//    @Schema(description = "任务组类型")
//    @TableField(value = "task_group_type")
//    private String taskGroupType;
//
//
//    /**
//     * 任务组
//     */
//    @Schema(description = "任务组")
//    @TableField(value = "task_group")
//    private String taskGroup;
//
//    /**
//     * 任务人
//     */
//    @Schema(description = "任务人")
//    @TableField(value = "task_superintendent")
//    private String taskSuperintendent;

    /**
     * 单据状态编码
     */
    @Schema(description = "单据状态编码")
    @TableField(value = "order_state")
    private String orderState;

    /**
     * 单据状态名称
     */
    @Schema(description = "单据状态名称")
    @TableField(value = "order_state_name")
    private String orderStateName;

    /**
     * 任务状态
     */
    @Schema(description = "任务状态")
    @TableField(value = "task_state")
    private String taskState;

    /**
     * 任务状态名称
     */
    @Schema(description = "任务状态名称")
    @TableField(exist = false)
    private String taskStateName;

    /**
     * 任务进度
     */
    @Schema(description = "任务进度")
    @TableField(value = "task_progress")
    private Double taskProgress;

    /**
     * 任务相关人员
     */
    @Schema(description = "任务相关人员")
    @TableField(exist = false)
    private TaskUserVO userVO;

//    /**
//     * 目标数量
//     */
//    @Schema(description = "目标数量")
//    @TableField(value = "target_quantity")
//    private BigDecimal targetQuantity;
//
//    /**
//     * 进展数量
//     */
//    @Schema(description = "进展数量")
//    @TableField(value = "progress_quantity")
//    private BigDecimal progressQuantity;

    /**
     * 根单据类型
     */
    @Schema(description = "根单据类型")
    @TableField(value = "root_order_category")
    private String rootOrderCategory;

    /**
     * 根单据编号
     */
    @Schema(description = "根单据编号")
    @TableField(value = "root_order_number")
    private String rootOrderNumber;

    /**
     * 根物料行
     */
    @Schema(description = "根物料行Id")
    @TableField(value = "root_material_line_id")
    private Long rootMaterialLineId;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

//    /**
//     * 创建人
//     */
//    @Schema(description = "创建人")
//    @TableField(value = "create_by")
//    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

//    /**
//     * 更新人
//     */
//    @Schema(description = "更新人")
//    @TableField(value = "update_by")
//    private String updateBy;
    public String getUniCode() {
        return this.orderCategory + Constant.UNDERLINE + this.getOrderNumber() + Constant.UNDERLINE + this.materialLineId;
    }

}
