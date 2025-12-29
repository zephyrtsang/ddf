package com.yelink.dfscommon.dto.dfs;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Description: 产线报工参数
 * @Author: zengzhengfu
 * @Date: 2022/7/7
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReportDTO {

    /**
     * 工单号
     */
    private String workOrder;
    /**
     * 0-投产  1-完成 2-挂起
     */
    private Integer action;

//    /**
//     * 关联的生产基本单元列表
//     */
//    private List<WorkOrderBasicUnitRelationInsertDTO> productBasicUnits;
//    /**
//     * 产线id
//     */
//    private Integer lineId;
//    /**
//     * 班组id
//     */
//    private Integer teamId;
//    /**
//     * 设备id
//     */
//    private Integer deviceId;
    /**
     * 投产时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    /**
     * 总数(用于计算每日报工数)
     */
    private Double total;

    /**
     * 报工id(用于计算每日报工数)
     */
    private Integer reportLineId;

    /**
     * 完成类型
     * 0-正常完成
     * 1-换线导致完成
     */
    private Integer completeType;

    /**
     * 操作人
     */
    private String username;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date fakerTime;

    /**
     * 是否允许自动新增报工记录
     * 条件：符合`完工自动报工`的配置条件下，完工时检查有无报工记录，如无报工记录，自动补充等于计划数的报工记录
     */
    @Schema(description = "是否允许自动新增报工记录")
    @TableField(exist = false)
    private Boolean isAutoReport;

    @Schema(description = "需要投产的生产基本单元id")
    private List<Integer> productBasicUnitIds = new ArrayList<>();

}
