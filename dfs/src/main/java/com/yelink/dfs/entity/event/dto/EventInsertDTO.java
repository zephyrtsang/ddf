package com.yelink.dfs.entity.event.dto;

import com.yelink.dfscommon.entity.AppendixInsertDTO;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * 异常管理: 事件小程序上报
 * @author idea
 */
@Data
@ToString
public class EventInsertDTO {


    /**
     * 告警定义编码（异常名称里获取）
     */
    private String definitionCode;

    /**
     * 影响工时(unit: h)
     */
    private Double influenceWorkHour;

    /**
     * 描述说明
     */
    private String explain;

    /**
     * 计入停线时长
     */
    private Boolean isStopLine;

    /**
     * 工单号
     */
    @NotBlank
    private String workOrderNumber;

    /**
     * 上传附件
     */
    private List<AppendixInsertDTO> appendixList;


}
