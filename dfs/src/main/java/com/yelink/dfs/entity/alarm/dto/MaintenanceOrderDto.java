package com.yelink.dfs.entity.alarm.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-07-19 11:01
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaintenanceOrderDto {

    private static final long serialVersionUID = 1L;

    /**
     * 自增ID
     */
    @Schema(description = "自增ID")
    private Integer id;

    /**
     * 维修工单号
     */
    @Schema(description = "维修工单号")
    private String repairOrderNum;

    /**
     * 设备编码
     */
    @Schema(description = "设备编码")
    private String deviceCode;

    /**
     * 告警编号ID
     */
    @Schema(description = "告警编号ID")
    private Integer alarmId;
    
    /**
     * 告警编号ID
     */
    @Schema(description = "告警编号ID")
    private String alarmCodeId;

    /**
     * 状态（1-创建 2-发放 3-完成 4-关闭 5-取消 6-未解决）
     */
    @Schema(description = "状态（1-创建 2-发放 3-完成 4-关闭 5-取消 6-未解决）")
    private Integer state;

    /**
     * 负责人
     */
    @Schema(description = "负责人")
    private String director;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 优先级
     */
    @Schema(description = "优先级")
    private String priority;

    /**
     * 期望完成日期
     */
    @Schema(description = "期望完成日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date expectCompletionDate;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String des;

    /**
     * 创建人名字
     */
    @Schema(description = "创建人名字")
    private String createByName;

    /**
     * 修改人姓名
     */
    @Schema(description = "修改人姓名")
    private String updateByName;

    /**
     * 设备名称
     */
    @Schema(description = "设备名称")
    private String deviceName;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    private String stateName;

    /**
     * 负责人名称
     */
    @Schema(description = "负责人名称")
    private String directorName;

}
