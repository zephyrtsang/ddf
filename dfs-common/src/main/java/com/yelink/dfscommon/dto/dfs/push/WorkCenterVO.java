package com.yelink.dfscommon.dto.dfs.push;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 按工艺路线下推工单的工作中心对象
 *
 * @author sunwu
 * @Date 2024/9/10 9:22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkCenterVO {

    /**
     * 工作中心id
     */
    @Schema(description = "工作中心id")
    private Integer workCenterId;
    /**
     * 工作中心编码
     */
    @Schema(description = "工作中心编码")
    private String workCenterCode;
    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    private String workCenterName;
    /**
     * 工作中心类型
     */
    @Schema(description = "工作中心类型")
    private String workCenterType;

    /**
     * 生产基本单元列表
     */
    @Schema(description = "生产基本单元列表")
    private List<ProductBasicUnitVO> productBasicUnitList;

}
