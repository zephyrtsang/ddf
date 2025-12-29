package com.yelink.dfs.entity.task.dto;

import com.yelink.dfs.entity.task.vo.TaskUserVO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;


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
public class TaskUpsertDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    @NotBlank(message = "单据类型不能为空")
    private String orderCategory;

    /**
     * 单据编码
     */
    @Schema(description = "单据编码")
    @NotBlank(message = "单据编码不能为空")
    private String orderNumber;

    /**
     * 单据表主键： 冗余信息，用于前端小程序跳转详情
     */
    @Schema(description = "单据表主键, 冗余信息，用于前端小程序跳转详情")
    private String orderId;

    /**
     * 物料
     */
    @Schema(description = "物料")
    private String materialCode;

    /**
     * 物料行
     */
    @Schema(description = "物料行Id")
    private Long materialLineId;

    /**
     * 上游单据类型
     */
    @Schema(description = "上游单据类型")
    private String upstreamOrderCategory;

    /**
     * 上游单据
     */
    @Schema(description = "上游单据")
    private String upstreamOrderNumber;

    /**
     * 上游物料行
     */
    @Schema(description = "上游物料行Id")
    private Integer upstreamMaterialLineId;

    /**
     * 单据状态编码
     */
    @Schema(description = "单据状态编码")
    private String orderState;

    /**
     * 单据状态名称
     */
    @Schema(description = "单据状态名称")
    private String orderStateName;

    /**
     * 任务状态
     */
    @Schema(description = "任务状态")
    private String taskState;

    /**
     * 任务进度
     */
    @Schema(description = "任务进度")
    private Double taskProgress;

    /**
     * 任务相关人员
     */
    @Schema(description = "任务相关人员")
    private TaskUserVO userVO;

    @Schema(description = "操作日志")
    private String log;

    @Schema(description = "操作人")
    private String operator;

    @Schema(description = "任务明细行")
    private List<TaskUpsertRowDTO> rows;

    @Schema(description = "是否刷新所有行, 当为true且为更新场景时，旧rows会先清空在插入新rows")
    private Boolean refreshAllRow;

}
