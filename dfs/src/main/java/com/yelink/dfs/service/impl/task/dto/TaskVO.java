package com.yelink.dfs.service.impl.task.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.sdk.task.constant.TaskStateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;


/**
 * 任务VO
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TaskVO {

    /**
     * Id
     */
    @Schema(description = "任务id")
    private Integer taskId;

    /**
     * 任务状态
     */
    @Schema(description = "任务状态")
    private String taskState;

    public String getTaskStateName() {
        return TaskStateEnum.getNameByCode(taskState);
    }

    /**
     * 任务进度
     */
    @Schema(description = "任务进度")
    private Double taskProgress;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    private String orderCategory;

    @Schema(description = "单据类型名称")
    private String orderCategoryName;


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
     * 单据编码
     */
    @Schema(description = "单据编码")
    private String orderNumber;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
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
     * 上游单据编码
     */
    @Schema(description = "上游单据编码")
    private String upstreamOrderNumber;

    /**
     * 上游物料行
     */
    @Schema(description = "上游物料行Id")
    private Long upstreamMaterialLineId;


    /**
     * 根单据类型
     */
    @Schema(description = "根单据类型")
    private String rootOrderCategory;

    /**
     * 根单据编号
     */
    @Schema(description = "根单据编号")
    private String rootOrderNumber;

    /**
     * 根物料行
     */
    @Schema(description = "根物料行Id")
    private Long rootMaterialLineId;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    private List<TaskVO> downStreamTasks;

}
