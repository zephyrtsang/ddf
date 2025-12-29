package com.yelink.dfs.open.v2.order.dto;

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
 * @Description: 工单状态变更参数
 * @Author: zengzhengfu
 * @Date: 2022/7/7
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderStateChangeDTO {

    @Schema(description = "生产工单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String workOrderNumber;

    @Schema(description = "工单状态(3-投产 4-挂起 5-完成)", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer state;

    @Schema(description = "工单投产时的投产时间,不填则默认为当前时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date investTime;

    @Schema(description = "工单完成时的完成类型(0-正常完成 1-换线导致完成),不填默认为0")
    private Integer completeType = 0;

    @Schema(description = "工单完成时，是否自动新增报工记录（完工时检查有无报工记录，如无报工记录，自动补充等于计划数的报工记录），不填默认为否")
    private Boolean isAutoReport = false;

    @Schema(description = "操作人(可以为空,为空则默认取token对应的用户)")
    private String username;

    @Schema(description = "需要投产的生产基本单元id")
    private List<Integer> productBasicUnitIds = new ArrayList<>();

}
