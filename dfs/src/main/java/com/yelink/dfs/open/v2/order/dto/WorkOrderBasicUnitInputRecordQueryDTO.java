package com.yelink.dfs.open.v2.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.common.sort.BasePageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class WorkOrderBasicUnitInputRecordQueryDTO extends BasePageDTO {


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
    @Schema(description = "生产基本单元名称, 模糊查, 性能差")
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
     * 开始时间下限
     */
    @Schema(description = "开始时间下限")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTimeLower;

    /**
     * 开始时间上限
     */
    @Schema(description = "开始时间上限")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTimeUpper;

    /**
     * 结束时间下限
     */
    @Schema(description = "结束时间下限")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTimeLower;

    /**
     * 结束时间上限
     */
    @Schema(description = "结束时间上限")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTimeUpper;

}
