package com.yelink.dfs.open.v2.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderBasicUnitInputRecordVO {

    /**
     * id
     */
    @Schema(description = "id")
    private String id;
    /**
     * 工作中心id
     */
    @Schema(description = "工作中心id")
    private Integer workCenterId;

    /**
     * 工作中心类型枚举：line, device, team
     */
    @Schema(description = "工作中心类型枚举：line, device, team")
    private String workCenterType;

    /**
     * 生产基本单元id
     */
    @Schema(description = "生产基本单元id")
    private Integer productionBasicUnitId;

    /**
     * 生产基本单元名称
     */
    @Schema(description = "生产基本单元名称")
    private String productionBasicUnitName;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    private String workOrderNumber;

    /**
     * 操作人账号
     */
    @Schema(description = "操作人账号")
    private String username;
    /**
     * 操作人昵称
     */
    @Schema(description = "操作人昵称")
    private String nickname;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /**
     * 结束时间
     */
    @Schema(description = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
}
