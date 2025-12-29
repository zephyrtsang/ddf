package com.yelink.dfscommon.dto.dfs;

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
 * @Description: 工单状态变更对象
 * @Author: zengzhengfu
 * @Date: 2022/7/7
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderProductBasicUnitChangeDTO {

    /**
     * 工单号
     */
    @Schema(description = "生产工单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String workOrderNumber;

    /**
     * 生产基本单元id
     */
    @Schema(description = "生产基本单元id", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Integer> productBasicUnitIds = new ArrayList<>();

    /**
     * 投产时间
     */
    @Schema(description = "投产时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    /**
     * 操作人
     */
    @Schema(description = "操作人")
    private String username;

}
